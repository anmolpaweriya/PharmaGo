package com.pharmago.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Common input validation helpers.
 */
public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static void requireNonBlank(String value, String fieldName) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    public static int parsePositiveInt(String value, String fieldName) {
        try {
            int n = Integer.parseInt(value.trim());
            if (n <= 0) {
                throw new IllegalArgumentException(fieldName + " must be greater than zero.");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }

    public static int parseNonNegativeInt(String value, String fieldName) {
        try {
            int n = Integer.parseInt(value.trim());
            if (n < 0) {
                throw new IllegalArgumentException(fieldName + " cannot be negative.");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }

    public static BigDecimal parsePrice(String value, String fieldName) {
        try {
            BigDecimal price = new BigDecimal(value.trim());
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(fieldName + " cannot be negative.");
            }
            return price;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid amount.");
        }
    }

    public static LocalDate parseOptionalDate(String value, String fieldName) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " must be yyyy-MM-dd.");
        }
    }

    public static void validateUsername(String username) {
        requireNonBlank(username, "Username");
        if (username.trim().length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters.");
        }
    }

    public static void validatePassword(String password) {
        requireNonBlank(password, "Password");
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
    }
}
