package com.finance.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Objects;

/**
 * Budget entity for tracking spending limits.
 * Demonstrates: Encapsulation, business logic in entity
 */
public class Budget {
    private Long id;
    private Long userId;
    private Long categoryId;
    private Category category;
    private BigDecimal amount;
    private int month; // 1-12
    private int year;
    private LocalDateTime createdAt;

    // Transient field for tracking spent amount
    private BigDecimal spentAmount = BigDecimal.ZERO;

    // Default constructor
    public Budget() {
        this.createdAt = LocalDateTime.now();
        YearMonth current = YearMonth.now();
        this.month = current.getMonthValue();
        this.year = current.getYear();
    }

    // Parameterized constructor
    public Budget(Long userId, Long categoryId, BigDecimal amount, int month, int year) {
        this();
        this.userId = userId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.month = month;
        this.year = year;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
        if (category != null) {
            this.categoryId = category.getId();
        }
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public BigDecimal getSpentAmount() {
        return spentAmount;
    }

    public void setSpentAmount(BigDecimal spentAmount) {
        this.spentAmount = spentAmount != null ? spentAmount : BigDecimal.ZERO;
    }

    // Business logic methods

    /**
     * Calculate remaining budget
     */
    public BigDecimal getRemainingAmount() {
        return amount.subtract(spentAmount);
    }

    /**
     * Calculate percentage of budget used
     */
    public double getUsagePercentage() {
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return spentAmount.divide(amount, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }

    /**
     * Check if budget is exceeded
     */
    public boolean isExceeded() {
        return spentAmount.compareTo(amount) > 0;
    }

    /**
     * Check if budget is near limit (>80%)
     */
    public boolean isNearLimit() {
        return getUsagePercentage() >= 80.0 && !isExceeded();
    }

    /**
     * Get budget status as string
     */
    public String getStatus() {
        if (isExceeded()) {
            return "EXCEEDED";
        } else if (isNearLimit()) {
            return "WARNING";
        } else {
            return "OK";
        }
    }

    /**
     * Get YearMonth for this budget
     */
    public YearMonth getPeriod() {
        return YearMonth.of(year, month);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Budget budget = (Budget) o;
        return Objects.equals(id, budget.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Budget{" +
                "id=" + id +
                ", category=" + (category != null ? category.getName() : categoryId) +
                ", amount=" + amount +
                ", spent=" + spentAmount +
                ", period=" + getPeriod() +
                ", status=" + getStatus() +
                '}';
    }
}
