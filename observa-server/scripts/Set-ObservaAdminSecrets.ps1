<#
.SYNOPSIS
    Configures Observa's administrator login and JWT signing secret as Windows user environment variables.

.DESCRIPTION
    - Prompts for the administrator password without echoing it.
    - Stores only its BCrypt hash (OBSERVA_ADMIN_PASSWORD_HASH); the plaintext password is never written anywhere.
    - Generates a random 256-bit JWT signing secret (OBSERVA_JWT_SECRET).
    - Nothing secret is printed. Restart IntelliJ and terminals afterwards so they see the new variables.

    The hash is computed with Spring Security's BCrypt implementation from your local Maven repository,
    so run `mvn package` in observa-server once before using this script.

.EXAMPLE
    .\Set-ObservaAdminSecrets.ps1 -Username observa-admin
#>
param(
    [Parameter(Mandatory = $true)]
    [string] $Username,

    # Keep an existing JWT secret (tokens already issued stay valid) instead of generating a new one.
    [switch] $KeepJwtSecret
)

$ErrorActionPreference = 'Stop'

$cryptoJar = Get-ChildItem "$env:USERPROFILE\.m2\repository\org\springframework\security\spring-security-crypto" -Recurse -Filter 'spring-security-crypto-*.jar' |
    Where-Object { $_.Name -notmatch 'sources|javadoc' } |
    Sort-Object { [version]($_.Directory.Name -replace '[^0-9.].*$', '') } -Descending |
    Select-Object -First 1
if (-not $cryptoJar) { throw 'spring-security-crypto not found in ~/.m2. Run "mvn package" in observa-server first.' }

$securePassword = Read-Host 'New administrator password' -AsSecureString
$confirmPassword = Read-Host 'Repeat the password' -AsSecureString
$plain = [Net.NetworkCredential]::new('', $securePassword).Password
if ($plain -ne [Net.NetworkCredential]::new('', $confirmPassword).Password) { throw 'Passwords do not match.' }
if ($plain.Length -lt 12) { throw 'Use at least 12 characters.' }

$javaFile = Join-Path ([IO.Path]::GetTempPath()) ("HashPassword-" + [guid]::NewGuid().ToString('N') + '.java')
Set-Content -Path $javaFile -Encoding ascii -Value @'
import org.springframework.security.crypto.bcrypt.BCrypt;

public class HashPassword {
    public static void main(String[] args) {
        System.out.print(BCrypt.hashpw(System.getenv("OBSERVA_PASSWORD_TO_HASH"), BCrypt.gensalt(12)));
    }
}
'@
try {
    # Passed through the child process environment, never on the command line.
    $env:OBSERVA_PASSWORD_TO_HASH = $plain
    $hash = & java -cp $cryptoJar.FullName $javaFile
    if ($LASTEXITCODE -ne 0 -or $hash -notmatch '^\$2a\$12\$.{53}$') { throw 'Hashing failed.' }
} finally {
    Remove-Item Env:OBSERVA_PASSWORD_TO_HASH -ErrorAction SilentlyContinue
    Remove-Item $javaFile -ErrorAction SilentlyContinue
    $plain = $null
}

[Environment]::SetEnvironmentVariable('OBSERVA_ADMIN_USERNAME', $Username, 'User')
[Environment]::SetEnvironmentVariable('OBSERVA_ADMIN_PASSWORD_HASH', $hash, 'User')

$existingSecret = [Environment]::GetEnvironmentVariable('OBSERVA_JWT_SECRET', 'User')
if ($KeepJwtSecret -and $existingSecret) {
    Write-Host 'Kept the existing OBSERVA_JWT_SECRET.'
} else {
    $bytes = New-Object byte[] 32
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    [Environment]::SetEnvironmentVariable('OBSERVA_JWT_SECRET', [Convert]::ToBase64String($bytes), 'User')
    Write-Host 'Generated a new OBSERVA_JWT_SECRET (previously issued tokens are now invalid).'
}

Write-Host "Set OBSERVA_ADMIN_USERNAME=$Username and OBSERVA_ADMIN_PASSWORD_HASH (BCrypt). Restart IntelliJ/terminals to pick them up."
