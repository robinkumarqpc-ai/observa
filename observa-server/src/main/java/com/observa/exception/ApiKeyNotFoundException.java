package com.observa.exception;

import lombok.Getter;

@Getter
public class ApiKeyNotFoundException extends RuntimeException {

    private final Long environmentId;
    private final Long apiKeyId;

    public ApiKeyNotFoundException(Long environmentId, Long apiKeyId) {
        super("API key with id " + apiKeyId + " was not found for environment with id " + environmentId);
        this.environmentId = environmentId;
        this.apiKeyId = apiKeyId;
    }
}
