package com.skillgaptwin.ai.exception;

/**
 * Thrown when login credentials do not match any valid account.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
