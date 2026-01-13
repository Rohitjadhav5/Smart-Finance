package com.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Transaction entity representing a financial transaction.
 * Demonstrates: Encapsulation, Comparable interface, Object composition
 */
public class Transaction implements Comparable<Transaction> {
    private Long id;
    private Long userId;
    private Long categoryId;
    private Category category; // Object composition
    private BigDecimal amount;
    private TransactionType type;
    private String description;
    private LocalDate transactionDate;
    private LocalDateTime createdAt;

    // Default constructor
    public Transaction() {
        this.createdAt = LocalDateTime.now();
        this.transactionDate = LocalDate.now();
    }

    // Parameterized constructor
    public Transaction(Long userId, Long categoryId, BigDecimal amount,
            TransactionType type, String description, LocalDate transactionDate) {
        this();
        this.userId = userId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.transactionDate = transactionDate;
    }

    // Builder pattern
    public static TransactionBuilder builder() {
        return new TransactionBuilder();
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
        if (amount != null && amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        this.amount = amount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns signed amount (negative for expenses)
     */
    public BigDecimal getSignedAmount() {
        return type == TransactionType.EXPENSE ? amount.negate() : amount;
    }

    /**
     * Compare by date (most recent first) for sorting
     */
    @Override
    public int compareTo(Transaction other) {
        return other.transactionDate.compareTo(this.transactionDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", type=" + type +
                ", amount=" + amount +
                ", category=" + (category != null ? category.getName() : categoryId) +
                ", date=" + transactionDate +
                ", description='" + description + '\'' +
                '}';
    }

    // Builder class
    public static class TransactionBuilder {
        private final Transaction transaction = new Transaction();

        public TransactionBuilder id(Long id) {
            transaction.setId(id);
            return this;
        }

        public TransactionBuilder userId(Long userId) {
            transaction.setUserId(userId);
            return this;
        }

        public TransactionBuilder categoryId(Long categoryId) {
            transaction.setCategoryId(categoryId);
            return this;
        }

        public TransactionBuilder category(Category category) {
            transaction.setCategory(category);
            return this;
        }

        public TransactionBuilder amount(BigDecimal amount) {
            transaction.setAmount(amount);
            return this;
        }

        public TransactionBuilder amount(double amount) {
            transaction.setAmount(BigDecimal.valueOf(amount));
            return this;
        }

        public TransactionBuilder type(TransactionType type) {
            transaction.setType(type);
            return this;
        }

        public TransactionBuilder description(String description) {
            transaction.setDescription(description);
            return this;
        }

        public TransactionBuilder date(LocalDate date) {
            transaction.setTransactionDate(date);
            return this;
        }

        public Transaction build() {
            return transaction;
        }
    }
}
