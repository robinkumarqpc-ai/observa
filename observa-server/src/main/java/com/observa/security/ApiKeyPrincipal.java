package com.observa.security;

/**
 * The authenticated monitored application environment behind an API key.
 * Deliberately holds identifiers only: never the raw key or its hash.
 */
public record ApiKeyPrincipal(
        Long apiKeyId,
        Long environmentId,
        Long applicationId
) {
}
