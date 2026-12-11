package com.observa.exception;

/**
 * Login failed. Deliberately does not say whether the username or the password was wrong.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid username or password");
    }
}
