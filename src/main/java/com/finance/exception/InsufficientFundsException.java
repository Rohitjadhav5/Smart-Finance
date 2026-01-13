package com.finance.exception;

import java.math.BigDecimal;

/**
 * Exception thrown when a transaction would exceed available funds or budget.
 * Demonstrates: Specialized exception with additional context
 */
public class InsufficientFundsException extends FinanceException {
    private final BigDecimal requiredAmount;
    private final BigDecimal availableAmount;

    public InsufficientFundsException(BigDecimal requiredAmount, BigDecimal availableAmount) {
        super(String.format("Insufficient funds: required %.2f, available %.2f",
                requiredAmount, availableAmount), "INSUFFICIENT_FUNDS");
        this.requiredAmount = requiredAmount;
        this.availableAmount = availableAmount;
    }

    public InsufficientFundsException(String message, BigDecimal requiredAmount, BigDecimal availableAmount) {
        super(message, "INSUFFICIENT_FUNDS");
        this.requiredAmount = requiredAmount;
        this.availableAmount = availableAmount;
    }

    public BigDecimal getRequiredAmount() {
        return requiredAmount;
    }

    public BigDecimal getAvailableAmount() {
        return availableAmount;
    }

    public BigDecimal getShortfall() {
        return requiredAmount.subtract(availableAmount);
    }
}
