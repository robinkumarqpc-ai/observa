package com.observa.dto;

import java.time.Instant;

public record ApplicationEnvironmentResponseDto(
        Long id,
        Long applicationId,
        String name,
        Instant createdAt
) {
}
