package com.observa.security;

import java.util.List;

import org.springframework.security.authentication.AbstractAuthenticationToken;

/**
 * Before authentication: carries the raw API key as credentials and has no principal.
 * After authentication: carries an {@link ApiKeyPrincipal} and no credentials.
 */
public class ApiKeyAuthenticationToken extends AbstractAuthenticationToken {

    private final ApiKeyPrincipal principal;
    private String rawApiKey;

    private ApiKeyAuthenticationToken(String rawApiKey) {
        super(List.of());
        this.rawApiKey = rawApiKey;
        this.principal = null;
        super.setAuthenticated(false);
    }

    private ApiKeyAuthenticationToken(ApiKeyPrincipal principal) {
        super(List.of());
        this.rawApiKey = null;
        this.principal = principal;
        super.setAuthenticated(true);
    }

    public static ApiKeyAuthenticationToken unauthenticated(String rawApiKey) {
        return new ApiKeyAuthenticationToken(rawApiKey);
    }

    public static ApiKeyAuthenticationToken authenticated(ApiKeyPrincipal principal) {
        return new ApiKeyAuthenticationToken(principal);
    }

    @Override
    public Object getCredentials() {
        return rawApiKey;
    }

    @Override
    public ApiKeyPrincipal getPrincipal() {
        return principal;
    }

    @Override
    public void setAuthenticated(boolean authenticated) {
        if (authenticated) {
            throw new IllegalArgumentException("Use ApiKeyAuthenticationToken.authenticated(...) instead");
        }
        super.setAuthenticated(false);
    }

    @Override
    public void eraseCredentials() {
        super.eraseCredentials();
        this.rawApiKey = null;
    }
}
