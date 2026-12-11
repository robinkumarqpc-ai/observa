<#
.SYNOPSIS
    Starts observa-server with its configuration loaded from your Windows user environment variables.

.DESCRIPTION
    Reads Observa's settings from the Windows User scope (where Set-ObservaAdminSecrets.ps1 and the
    database setup store them), copies them into this PowerShell process only, validates them, and starts
    the application with `spring-boot:run` (Maven wrapper if present, otherwise installed Maven).

    - Secret values are never printed; only variable names and "set"/"missing" are shown.
    - Nothing is written to disk and no user-level variables are changed.
    - When the application stops, the process environment is restored to what it was before.

.PARAMETER ValidateOnly
    Check the configuration and exit without starting the application.

.EXAMPLE
    .\scripts\Run-ObservaServer.ps1

.EXAMPLE
    .\scripts\Run-ObservaServer.ps1 -ValidateOnly
#>
param(
    [switch] $ValidateOnly
)

$ErrorActionPreference = 'Stop'

# Required by application.properties (no default there).
$RequiredVariables = @(
    'OBSERVA_DB_USERNAME',
    'OBSERVA_DB_PASSWORD',
    'OBSERVA_ADMIN_USERNAME',
    'OBSERVA_ADMIN_PASSWORD_HASH',
    'OBSERVA_JWT_SECRET'
)

# Have defaults in application.properties; copied only when you have set them.
$OptionalVariables = @(
    'OBSERVA_DB_URL',
    'OBSERVA_JWT_EXPIRATION'
)

$projectRoot = Split-Path -Parent $PSScriptRoot

function Get-UserVariable([string] $Name) {
    $value = [Environment]::GetEnvironmentVariable($Name, 'User')
    if ([string]::IsNullOrWhiteSpace($value)) { return $null }
    return $value
}

# ---- 1. Read and validate (names only are ever printed) -------------------------------------------
$values = @{}
$missing = @()
foreach ($name in $RequiredVariables) {
    $value = Get-UserVariable $name
    if ($null -eq $value) { $missing += $name } else { $values[$name] = $value }
}
foreach ($name in $OptionalVariables) {
    $value = Get-UserVariable $name
    if ($null -ne $value) { $values[$name] = $value }
}

if ($missing.Count -gt 0) {
    Write-Host ''
    Write-Host 'Cannot start observa-server: these Windows user environment variables are not set:' -ForegroundColor Red
    $missing | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
    Write-Host ''
    Write-Host 'How to fix:'
    if ($missing | Where-Object { $_ -like 'OBSERVA_ADMIN_*' -or $_ -eq 'OBSERVA_JWT_SECRET' }) {
        Write-Host '  Admin login / JWT:  .\scripts\Set-ObservaAdminSecrets.ps1 -Username <admin-name>'
    }
    if ($missing | Where-Object { $_ -like 'OBSERVA_DB_*' }) {
        Write-Host '  Database:           [Environment]::SetEnvironmentVariable(''<NAME>'', ''<value>'', ''User'')'
        Write-Host '                      (for the password, enter it via Read-Host -AsSecureString so it is not echoed)'
    }
    Write-Host '  Then open a new terminal and run this script again.'
    exit 1
}

# Format checks that fail fast with a clear message instead of a long Spring startup error.
$invalid = @()
if ($values['OBSERVA_ADMIN_PASSWORD_HASH'] -notmatch '^\$2[aby]?\$\d{2}\$.{53}$') {
    $invalid += 'OBSERVA_ADMIN_PASSWORD_HASH (must be a BCrypt hash, not a plaintext password)'
}
try {
    if ([Convert]::FromBase64String($values['OBSERVA_JWT_SECRET'].Trim()).Length -lt 32) {
        $invalid += 'OBSERVA_JWT_SECRET (must decode to at least 32 bytes)'
    }
} catch {
    $invalid += 'OBSERVA_JWT_SECRET (must be Base64-encoded)'
}
if ($invalid.Count -gt 0) {
    Write-Host ''
    Write-Host 'Cannot start observa-server: these variables are set but invalid:' -ForegroundColor Red
    $invalid | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
    Write-Host ''
    Write-Host 'Re-run .\scripts\Set-ObservaAdminSecrets.ps1 to regenerate them.'
    exit 1
}

Write-Host 'Observa configuration (values hidden):'
foreach ($name in $RequiredVariables) { Write-Host ("  {0,-28} set" -f $name) }
foreach ($name in $OptionalVariables) {
    $state = if ($values.ContainsKey($name)) { 'set' } else { 'not set (application default)' }
    Write-Host ("  {0,-28} {1}" -f $name, $state)
}

if ($ValidateOnly) {
    Write-Host ''
    Write-Host 'Configuration is complete. (-ValidateOnly: application not started.)' -ForegroundColor Green
    exit 0
}

# ---- 2. Choose Maven ------------------------------------------------------------------------------
$wrapper = Join-Path $projectRoot 'mvnw.cmd'
if (Test-Path $wrapper) {
    $maven = $wrapper
} else {
    $installed = Get-Command mvn -ErrorAction SilentlyContinue
    if (-not $installed) {
        Write-Host 'Neither mvnw.cmd nor an installed Maven (mvn) was found.' -ForegroundColor Red
        exit 1
    }
    $maven = $installed.Source
}

# ---- 3. Copy into this process only, run, then restore ---------------------------------------------
$previous = @{}
foreach ($name in $values.Keys) {
    $previous[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
    [Environment]::SetEnvironmentVariable($name, $values[$name], 'Process')   # same as $env:<NAME> = ...
}

Write-Host ''
Write-Host "Starting observa-server with: $maven spring-boot:run"
Write-Host 'Press Ctrl+C to stop.'
Write-Host ''

$exitCode = 1
Push-Location $projectRoot
try {
    & $maven -f (Join-Path $projectRoot 'pom.xml') spring-boot:run
    $exitCode = $LASTEXITCODE
} finally {
    Pop-Location
    # Remove the secrets from this terminal's environment again.
    foreach ($name in $previous.Keys) {
        [Environment]::SetEnvironmentVariable($name, $previous[$name], 'Process')
    }
    $values.Clear()
}
exit $exitCode
