package com.observa.exception;

import lombok.Getter;

@Getter
public class EnvironmentAlreadyExistsException extends RuntimeException {

    private final Long applicationId;
    private final String environmentName;

    public EnvironmentAlreadyExistsException(Long applicationId, String environmentName) {
        super(message(applicationId, environmentName));
        this.applicationId = applicationId;
        this.environmentName = environmentName;
    }

    /**
     * Used when the database unique constraint detects the duplicate (for example, a concurrent registration).
     */
    public EnvironmentAlreadyExistsException(Long applicationId, String environmentName, Throwable cause) {
        super(message(applicationId, environmentName), cause);
        this.applicationId = applicationId;
        this.environmentName = environmentName;
    }

    private static String message(Long applicationId, String environmentName) {
        return "Environment '" + environmentName + "' already exists for application with id " + applicationId;
    }
}
