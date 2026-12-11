package com.observa.exception;

import lombok.Getter;

@Getter
public class ApplicationEnvironmentNotFoundException extends RuntimeException {

    private final Long applicationId;
    private final Long environmentId;

    public ApplicationEnvironmentNotFoundException(Long applicationId, Long environmentId) {
        super("Environment with id " + environmentId + " was not found for application with id " + applicationId);
        this.applicationId = applicationId;
        this.environmentId = environmentId;
    }
}
