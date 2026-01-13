package com.finance.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Input validation utility.
 * Demonstrates: Regex validation, defensive programming
 */
public class InputValidator {
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z ]{2,50}$");
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");

    private InputValidator() {
        // Utility class
    }

    /**
     * Validate username format
     */
    public static ValidationResult validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return ValidationResult.invalid("Username is required");
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return ValidationResult.invalid("Username must be 3-20 characters, alphanumeric and underscore only");
        }
        return ValidationResult.valid();
    }

    /**
     * Validate password strength
     */
    public static ValidationResult validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return ValidationResult.invalid("Password is required");
        }
        if (password.length() < 6) {
            return ValidationResult.invalid("Password must be at least 6 characters");
        }
        if (password.length() > 50) {
            return ValidationResult.invalid("Password must not exceed 50 characters");
        }
        return ValidationResult.valid();
    }

    /**
     * Validate email format
     */
    public static ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return ValidationResult.valid(); // Email is optional
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return ValidationResult.invalid("Invalid email format");
        }
        return ValidationResult.valid();
    }

    /**
     * Validate name format
     */
    public static ValidationResult validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return ValidationResult.valid(); // Name is optional
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            return ValidationResult.invalid("Name must be 2-50 characters, letters only");
        }
        return ValidationResult.valid();
    }

    /**
     * Validate amount
     */
    public static ValidationResult validateAmount(String amountStr) {
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return ValidationResult.invalid("Amount is required");
        }

        String cleaned = amountStr.replace(",", "").replace("₹", "").trim();

        if (!AMOUNT_PATTERN.matcher(cleaned).matches()) {
            return ValidationResult.invalid("Invalid amount format");
        }

        try {
            BigDecimal amount = new BigDecimal(cleaned);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return ValidationResult.invalid("Amount must be greater than zero");
            }
            if (amount.compareTo(new BigDecimal("99999999.99")) > 0) {
                return ValidationResult.invalid("Amount is too large");
            }
        } catch (NumberFormatException e) {
            return ValidationResult.invalid("Invalid amount");
        }

        return ValidationResult.valid();
    }

    /**
     * Validate amount (BigDecimal)
     */
    public static ValidationResult validateAmount(BigDecimal amount) {
        if (amount == null) {
            return ValidationResult.invalid("Amount is required");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ValidationResult.invalid("Amount must be greater than zero");
        }
        if (amount.compareTo(new BigDecimal("99999999.99")) > 0) {
            return ValidationResult.invalid("Amount is too large");
        }
        return ValidationResult.valid();
    }

    /**
     * Validate date
     */
    public static ValidationResult validateDate(LocalDate date) {
        if (date == null) {
            return ValidationResult.invalid("Date is required");
        }
        if (date.isAfter(LocalDate.now().plusDays(1))) {
            return ValidationResult.invalid("Date cannot be in the future");
        }
        if (date.isBefore(LocalDate.now().minusYears(10))) {
            return ValidationResult.invalid("Date is too old");
        }
        return ValidationResult.valid();
    }

    /**
     * Validate menu choice
     */
    public static ValidationResult validateMenuChoice(String input, int min, int max) {
        if (input == null || input.trim().isEmpty()) {
            return ValidationResult.invalid("Please enter a choice");
        }

        try {
            int choice = Integer.parseInt(input.trim());
            if (choice < min || choice > max) {
                return ValidationResult.invalid("Choice must be between " + min + " and " + max);
            }
            return ValidationResult.valid();
        } catch (NumberFormatException e) {
            return ValidationResult.invalid("Please enter a valid number");
        }
    }

    /**
     * Parse integer with validation
     */
    public static Integer parseInteger(String input) {
        if (input == null || input.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Parse BigDecimal amount
     */
    public static BigDecimal parseAmount(String input) {
        if (input == null || input.trim().isEmpty()) {
            return null;
        }
        String cleaned = input.replace(",", "").replace("₹", "").trim();
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Validation result holder
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;

        private ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }

        public static ValidationResult valid() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult invalid(String message) {
            return new ValidationResult(false, message);
        }

        public boolean isValid() {
            return valid;
        }

        public boolean isInvalid() {
            return !valid;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
