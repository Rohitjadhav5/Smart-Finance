package com.finance.model;

/**
 * Enum representing transaction types.
 * Demonstrates: Enum with properties and methods
 */
public enum TransactionType {
    INCOME("Income", "+", "\u001B[32m"), // Green for income
    EXPENSE("Expense", "-", "\u001B[31m"); // Red for expense

    private final String displayName;
    private final String symbol;
    private final String colorCode;

    TransactionType(String displayName, String symbol, String colorCode) {
        this.displayName = displayName;
        this.symbol = symbol;
        this.colorCode = colorCode;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getColorCode() {
        return colorCode;
    }

    public boolean isIncome() {
        return this == INCOME;
    }

    public boolean isExpense() {
        return this == EXPENSE;
    }

    public static TransactionType fromString(String type) {
        for (TransactionType t : values()) {
            if (t.name().equalsIgnoreCase(type) || t.displayName.equalsIgnoreCase(type)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Unknown transaction type: " + type);
    }
}
