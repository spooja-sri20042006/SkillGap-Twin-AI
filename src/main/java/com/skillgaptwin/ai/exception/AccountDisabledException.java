package com.skillgaptwin.ai.exception;

/**
 * Thrown when an inactive or suspended account attempts to authenticate.
 */
public class AccountDisabledException extends RuntimeException {

    public AccountDisabledException(String message) {
        super(message);
    }
}
