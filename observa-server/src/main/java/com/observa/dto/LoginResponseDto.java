package com.observa.dto;

import java.time.Instant;

public record LoginResponseDto(
        String accessToken,
        String tokenType,
        long expiresIn,
        Instant expiresAt
) {

    // Keep the bearer token out of accidental logging.
    @Override
    public String toString() {
        return "LoginResponseDto[accessToken=***, tokenType=" + tokenType + ", expiresIn=" + expiresIn
                + ", expiresAt=" + expiresAt + "]";
    }
}
