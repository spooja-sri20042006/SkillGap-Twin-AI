package com.skillgaptwin.ai.exception;

/**
 * Thrown when client input violates business rules.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
