package com.observa.dto;

import java.time.Instant;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record RequestTelemetryDto(

        @NotBlank
        @Pattern(regexp = "GET|POST|PUT|PATCH|DELETE|HEAD|OPTIONS|TRACE",
                message = "must be a valid HTTP method")
        String method,

        @NotBlank
        @Size(max = 2048)
        @Pattern(regexp = "/.*", message = "must start with /")
        String uri,

        @NotNull
        @Min(100)
        @Max(599)
        Integer status,

        @NotNull
        @PositiveOrZero
        Long durationMs,

        @NotNull
        Instant observedAt
) {
}
