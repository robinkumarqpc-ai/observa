package com.observa.dto;

import java.time.Instant;

/**
 * Result of revoking an API key. Never contains the raw key or its hash.
 */
public record ApplicationApiKeyRevocationResponseDto(
        Long id,
        Long environmentId,
        Instant createdAt,
        Instant revokedAt
) {
}
