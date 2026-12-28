package com.skillgaptwin.ai.exception;

/**
 * Thrown when creating a record that violates uniqueness rules.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
