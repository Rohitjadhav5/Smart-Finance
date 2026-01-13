package com.finance.exception;

/**
 * Base exception for all finance-related exceptions.
 * Demonstrates: Custom exception hierarchy, exception chaining
 */
public class FinanceException extends Exception {
    private final String errorCode;

    public FinanceException(String message) {
        super(message);
        this.errorCode = "FINANCE_ERROR";
    }

    public FinanceException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public FinanceException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "FINANCE_ERROR";
    }

    public FinanceException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s", errorCode, getMessage());
    }
}
