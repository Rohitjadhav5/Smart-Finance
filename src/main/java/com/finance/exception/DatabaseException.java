package com.finance.exception;

/**
 * Exception thrown for database-related errors.
 * Demonstrates: Runtime exception for unchecked errors, wrapping SQLException
 */
public class DatabaseException extends RuntimeException {
    private final String sqlState;
    private final String operation;

    public DatabaseException(String message) {
        super(message);
        this.sqlState = null;
        this.operation = null;
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
        this.sqlState = extractSqlState(cause);
        this.operation = null;
    }

    public DatabaseException(String operation, String message, Throwable cause) {
        super(message, cause);
        this.sqlState = extractSqlState(cause);
        this.operation = operation;
    }

    public String getSqlState() {
        return sqlState;
    }

    public String getOperation() {
        return operation;
    }

    private String extractSqlState(Throwable cause) {
        if (cause instanceof java.sql.SQLException) {
            return ((java.sql.SQLException) cause).getSQLState();
        }
        return null;
    }

    /**
     * Check if this is a connection-related error
     */
    public boolean isConnectionError() {
        return sqlState != null && sqlState.startsWith("08");
    }

    /**
     * Check if this is a constraint violation
     */
    public boolean isConstraintViolation() {
        return sqlState != null && sqlState.startsWith("23");
    }

    /**
     * Check if this is a duplicate key error
     */
    public boolean isDuplicateKey() {
        return sqlState != null && sqlState.equals("23505");
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("DatabaseException");
        if (operation != null) {
            sb.append("[").append(operation).append("]");
        }
        if (sqlState != null) {
            sb.append(" (SQLState: ").append(sqlState).append(")");
        }
        sb.append(": ").append(getMessage());
        return sb.toString();
    }
}
