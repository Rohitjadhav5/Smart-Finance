package com.finance.model;

import java.util.Objects;

/**
 * Category entity for grouping transactions.
 * Demonstrates: Encapsulation, enum association
 */
public class Category {
    private Long id;
    private String name;
    private TransactionType type;
    private String icon;
    private Long userId; // null for default categories
    private boolean isDefault;

    // Default constructor
    public Category() {
    }

    // Parameterized constructor
    public Category(String name, TransactionType type, String icon) {
        this.name = name;
        this.type = type;
        this.icon = icon;
        this.isDefault = false;
    }

    // Full constructor
    public Category(Long id, String name, TransactionType type, String icon, Long userId, boolean isDefault) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.icon = icon;
        this.userId = userId;
        this.isDefault = isDefault;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    /**
     * Returns formatted display string with icon
     */
    public String getDisplayName() {
        return (icon != null ? icon + " " : "") + name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Category category = (Category) o;
        return Objects.equals(id, category.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", icon='" + icon + '\'' +
                '}';
    }
}
