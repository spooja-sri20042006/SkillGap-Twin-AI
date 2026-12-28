package com.skillgaptwin.ai.validation;

import com.skillgaptwin.ai.exception.BadRequestException;

import java.nio.charset.StandardCharsets;

/**
 * Reusable password strength validator.
 * Enforces BCrypt's 72-byte UTF-8 ceiling and character complexity rules.
 */
public final class PasswordPolicyValidator {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_UTF8_BYTES = 72;

    private PasswordPolicyValidator() {
    }

    public static void validateOrThrow(String password) {
        if (password == null || password.isEmpty()) {
            throw new BadRequestException("Password is required");
        }
        int utf8Bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (password.length() < MIN_LENGTH || utf8Bytes > MAX_UTF8_BYTES) {
            throw new BadRequestException("Password must be at least 8 characters and at most 72 UTF-8 bytes");
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isWhitespace(ch)) {
                throw new BadRequestException("Password must not contain whitespace");
            } else if (Character.isUpperCase(ch)) {
                hasUpper = true;
            } else if (Character.isLowerCase(ch)) {
                hasLower = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            } else {
                hasSpecial = true;
            }
        }

        if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
            throw new BadRequestException(
                    "Password must include uppercase, lowercase, digit, and special characters");
        }
    }
}
