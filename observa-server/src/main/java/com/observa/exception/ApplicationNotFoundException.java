package com.observa.exception;

import lombok.Getter;

@Getter
public class ApplicationNotFoundException extends RuntimeException {

    private final Long applicationId;

    public ApplicationNotFoundException(Long applicationId) {
        super("Application with id " + applicationId + " was not found");
        this.applicationId = applicationId;
    }
}
