package com.observa.dto;

import java.time.Instant;

public record ApplicationResponseDto(
        Long id,
        String name,
        String description,
        Instant createdAt
) {
}
