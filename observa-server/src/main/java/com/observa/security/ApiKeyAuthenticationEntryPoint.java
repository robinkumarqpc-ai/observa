package com.observa.security;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/**
 * Writes the 401 response for missing, invalid or revoked API keys. This runs inside the security filter
 * chain, before Spring MVC, so GlobalExceptionHandler never sees these failures.
 */
@Component
public class ApiKeyAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final SecurityProblemWriter problemWriter;

    public ApiKeyAuthenticationEntryPoint(SecurityProblemWriter problemWriter) {
        this.problemWriter = problemWriter;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        // The exception itself is never exposed: the client only learns that a valid key is required.
        problemWriter.write(request, response, HttpStatus.UNAUTHORIZED, "Unauthorized", "A valid API key is required");
    }
}
