package com.observa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank
        @Size(max = 100)
        String username,

        @NotBlank
        @Size(max = 200)
        String password
) {

    // Records print every component by default; keep the password out of logs.
    @Override
    public String toString() {
        return "LoginRequest[username=" + username + ", password=***]";
    }
}
