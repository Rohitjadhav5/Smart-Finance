package com.finance.exception;

/**
 * Exception thrown for invalid transaction data.
 * Demonstrates: Validation exception with field context
 */
public class InvalidTransactionException extends FinanceException {
    private final String fieldName;
    private final Object invalidValue;

    public InvalidTransactionException(String message) {
        super(message, "INVALID_TRANSACTION");
        this.fieldName = null;
        this.invalidValue = null;
    }

    public InvalidTransactionException(String fieldName, Object invalidValue, String message) {
        super(message, "INVALID_TRANSACTION");
        this.fieldName = fieldName;
        this.invalidValue = invalidValue;
    }

    public InvalidTransactionException(String message, Throwable cause) {
        super(message, "INVALID_TRANSACTION", cause);
        this.fieldName = null;
        this.invalidValue = null;
    }

    public String getFieldName() {
        return fieldName;
    }

    public Object getInvalidValue() {
        return invalidValue;
    }

    @Override
    public String toString() {
        if (fieldName != null) {
            return String.format("[%s] Field '%s' has invalid value '%s': %s",
                    getErrorCode(), fieldName, invalidValue, getMessage());
        }
        return super.toString();
    }
}
