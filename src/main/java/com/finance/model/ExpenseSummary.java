package com.finance.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

/**
 * Summary of expenses for a given period.
 * Demonstrates: Aggregation, Map usage, computed properties
 */
public class ExpenseSummary {
    private final YearMonth period;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private final Map<String, BigDecimal> categoryBreakdown;
    private int transactionCount;

    public ExpenseSummary(YearMonth period) {
        this.period = period;
        this.totalIncome = BigDecimal.ZERO;
        this.totalExpense = BigDecimal.ZERO;
        this.categoryBreakdown = new HashMap<>();
        this.transactionCount = 0;
    }

    // Getters
    public YearMonth getPeriod() {
        return period;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public Map<String, BigDecimal> getCategoryBreakdown() {
        return new HashMap<>(categoryBreakdown); // Return defensive copy
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    // Computed properties

    /**
     * Net savings (income - expense)
     */
    public BigDecimal getNetSavings() {
        return totalIncome.subtract(totalExpense);
    }

    /**
     * Savings rate as percentage
     */
    public double getSavingsRate() {
        if (totalIncome.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return getNetSavings()
                .divide(totalIncome, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }

    /**
     * Check if profitable (income > expense)
     */
    public boolean isProfitable() {
        return getNetSavings().compareTo(BigDecimal.ZERO) > 0;
    }

    // Methods to add data

    public void addIncome(BigDecimal amount) {
        this.totalIncome = this.totalIncome.add(amount);
        this.transactionCount++;
    }

    public void addExpense(BigDecimal amount, String categoryName) {
        this.totalExpense = this.totalExpense.add(amount);
        this.categoryBreakdown.merge(categoryName, amount, BigDecimal::add);
        this.transactionCount++;
    }

    public void addTransaction(Transaction transaction) {
        if (transaction.getType() == TransactionType.INCOME) {
            addIncome(transaction.getAmount());
        } else {
            String categoryName = transaction.getCategory() != null
                    ? transaction.getCategory().getName()
                    : "Uncategorized";
            addExpense(transaction.getAmount(), categoryName);
        }
    }

    /**
     * Get the highest expense category
     */
    public String getTopExpenseCategory() {
        return categoryBreakdown.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    /**
     * Get percentage for a category
     */
    public double getCategoryPercentage(String categoryName) {
        if (totalExpense.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        BigDecimal categoryAmount = categoryBreakdown.getOrDefault(categoryName, BigDecimal.ZERO);
        return categoryAmount.divide(totalExpense, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }

    @Override
    public String toString() {
        return "ExpenseSummary{" +
                "period=" + period +
                ", totalIncome=" + totalIncome +
                ", totalExpense=" + totalExpense +
                ", netSavings=" + getNetSavings() +
                ", savingsRate=" + String.format("%.2f%%", getSavingsRate()) +
                ", transactionCount=" + transactionCount +
                '}';
    }
}
