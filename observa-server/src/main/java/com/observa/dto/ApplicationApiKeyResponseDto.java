package com.observa.dto;

import java.time.Instant;

/**
 * Returned once, when a key is issued. {@code apiKey} is the only place the raw secret ever appears.
 */
public record ApplicationApiKeyResponseDto(
        Long id,
        Long environmentId,
        String apiKey,
        Instant createdAt
) {

    // Records print every component by default; keep the secret out of logs and debug output.
    @Override
    public String toString() {
        return "ApplicationApiKeyResponseDto[id=" + id + ", environmentId=" + environmentId
                + ", apiKey=***, createdAt=" + createdAt + "]";
    }
}
