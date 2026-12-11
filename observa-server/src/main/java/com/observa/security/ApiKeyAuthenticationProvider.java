package com.observa.security;

import com.observa.model.ApplicationApiKey;
import com.observa.model.ApplicationEnvironment;
import com.observa.repository.ApplicationApiKeyRepository;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

@Component
public class ApiKeyAuthenticationProvider implements AuthenticationProvider {

    // Same message for unknown, revoked and malformed keys, so existence is never disclosed.
    private static final String INVALID_API_KEY = "Invalid API key";

    private final ApiKeyHasher apiKeyHasher;
    private final ApplicationApiKeyRepository apiKeyRepository;

    public ApiKeyAuthenticationProvider(ApiKeyHasher apiKeyHasher, ApplicationApiKeyRepository apiKeyRepository) {
        this.apiKeyHasher = apiKeyHasher;
        this.apiKeyRepository = apiKeyRepository;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        if (!(authentication.getCredentials() instanceof String rawApiKey) || rawApiKey.isBlank()) {
            throw new BadCredentialsException(INVALID_API_KEY);
        }

        ApplicationApiKey apiKey = apiKeyRepository.findByKeyHashAndRevokedAtIsNull(apiKeyHasher.hash(rawApiKey))
                .orElseThrow(() -> new BadCredentialsException(INVALID_API_KEY));

        ApplicationEnvironment environment = apiKey.getEnvironment();
        ApiKeyPrincipal principal = new ApiKeyPrincipal(
                apiKey.getId(),
                environment.getId(),
                environment.getApplication().getId()); // the application's ID is known without loading it

        return ApiKeyAuthenticationToken.authenticated(principal);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return ApiKeyAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
