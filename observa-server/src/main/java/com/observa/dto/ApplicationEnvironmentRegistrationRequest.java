package com.observa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplicationEnvironmentRegistrationRequest(

        @NotBlank
        @Size(max = 50)
        String name
) {
}
