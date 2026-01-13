package com.finance.service;

import com.finance.dao.BudgetDAO;
import com.finance.dao.CategoryDAO;
import com.finance.dao.TransactionDAO;
import com.finance.exception.FinanceException;
import com.finance.exception.ResourceNotFoundException;
import com.finance.model.Budget;
import com.finance.model.Category;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * Service for budget management.
 * Demonstrates: Business logic, budget tracking
 */
public class BudgetService {
    private final BudgetDAO budgetDAO;
    private final CategoryDAO categoryDAO;
    private final TransactionDAO transactionDAO;

    public BudgetService() {
        this.budgetDAO = new BudgetDAO();
        this.categoryDAO = new CategoryDAO();
        this.transactionDAO = new TransactionDAO();
    }

    /**
     * Create a budget for a category
     */
    public Budget createBudget(Long userId, Long categoryId, BigDecimal amount, YearMonth period)
            throws FinanceException {
        // Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new FinanceException("Budget amount must be greater than zero");
        }

        // Verify category exists
        Category category = categoryDAO.findById(categoryId)
                .orElseThrow(() -> new FinanceException("Category not found"));

        // Check if budget already exists
        if (budgetDAO.findByCategoryAndPeriod(userId, categoryId, period).isPresent()) {
            throw new FinanceException("Budget already exists for this category and period");
        }

        Budget budget = new Budget(userId, categoryId, amount, period.getMonthValue(), period.getYear());
        budget.setCategory(category);

        return budgetDAO.create(budget);
    }

    /**
     * Get budget by ID
     */
    public Budget getBudget(Long id) throws ResourceNotFoundException {
        return budgetDAO.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget", id));
    }

    /**
     * Get all budgets for a user in a specific period
     */
    public List<Budget> getBudgetsForPeriod(Long userId, YearMonth period) {
        List<Budget> budgets = budgetDAO.findByUserIdAndPeriod(userId, period);

        // Calculate spent amount for each budget
        for (Budget budget : budgets) {
            if (budget.getCategoryId() != null) {
                BigDecimal spent = transactionDAO.getExpenseByCategory(
                        userId, budget.getCategoryId(), period);
                budget.setSpentAmount(spent);
            }
        }

        return budgets;
    }

    /**
     * Get all budgets for user
     */
    public List<Budget> getAllBudgets(Long userId) {
        return budgetDAO.findByUserId(userId);
    }

    /**
     * Get budget for specific category and period
     */
    public Budget getBudgetForCategory(Long userId, Long categoryId, YearMonth period)
            throws ResourceNotFoundException {
        Budget budget = budgetDAO.findByCategoryAndPeriod(userId, categoryId, period)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found for this category"));

        // Calculate spent amount
        BigDecimal spent = transactionDAO.getExpenseByCategory(userId, categoryId, period);
        budget.setSpentAmount(spent);

        return budget;
    }

    /**
     * Update budget amount
     */
    public Budget updateBudget(Long id, BigDecimal newAmount) throws FinanceException, ResourceNotFoundException {
        if (newAmount == null || newAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new FinanceException("Budget amount must be greater than zero");
        }

        Budget budget = getBudget(id);
        budget.setAmount(newAmount);

        return budgetDAO.update(budget);
    }

    /**
     * Delete budget
     */
    public void deleteBudget(Long id) throws FinanceException {
        if (!budgetDAO.delete(id)) {
            throw new FinanceException("Failed to delete budget");
        }
    }

    /**
     * Get total budgeted amount for period
     */
    public BigDecimal getTotalBudget(Long userId, YearMonth period) {
        return budgetDAO.getTotalBudget(userId, period);
    }

    /**
     * Get total spent amount for period (all categories)
     */
    public BigDecimal getTotalSpent(Long userId, YearMonth period) {
        return transactionDAO.getTotalExpense(userId, period);
    }

    /**
     * Get overall budget status
     */
    public BudgetStatus getOverallStatus(Long userId, YearMonth period) {
        BigDecimal totalBudget = getTotalBudget(userId, period);
        BigDecimal totalSpent = getTotalSpent(userId, period);

        return new BudgetStatus(totalBudget, totalSpent);
    }

    /**
     * Get budgets that are exceeded
     */
    public List<Budget> getExceededBudgets(Long userId, YearMonth period) {
        return getBudgetsForPeriod(userId, period).stream()
                .filter(Budget::isExceeded)
                .toList();
    }

    /**
     * Get budgets near limit (>80%)
     */
    public List<Budget> getNearLimitBudgets(Long userId, YearMonth period) {
        return getBudgetsForPeriod(userId, period).stream()
                .filter(Budget::isNearLimit)
                .toList();
    }

    /**
     * Copy budgets to next month
     */
    public int copyBudgetsToNextMonth(Long userId, YearMonth fromPeriod) {
        YearMonth toPeriod = fromPeriod.plusMonths(1);
        return budgetDAO.copyBudgetsToNextMonth(userId, fromPeriod, toPeriod);
    }

    /**
     * Budget status summary
     */
    public static class BudgetStatus {
        private final BigDecimal totalBudget;
        private final BigDecimal totalSpent;
        private final BigDecimal remaining;
        private final double usagePercentage;
        private final String status;

        public BudgetStatus(BigDecimal totalBudget, BigDecimal totalSpent) {
            this.totalBudget = totalBudget;
            this.totalSpent = totalSpent;
            this.remaining = totalBudget.subtract(totalSpent);

            if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
                this.usagePercentage = totalSpent.divide(totalBudget, 4, java.math.RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .doubleValue();
            } else {
                this.usagePercentage = 0;
            }

            if (remaining.compareTo(BigDecimal.ZERO) < 0) {
                this.status = "EXCEEDED";
            } else if (usagePercentage >= 80) {
                this.status = "WARNING";
            } else {
                this.status = "OK";
            }
        }

        public BigDecimal getTotalBudget() {
            return totalBudget;
        }

        public BigDecimal getTotalSpent() {
            return totalSpent;
        }

        public BigDecimal getRemaining() {
            return remaining;
        }

        public double getUsagePercentage() {
            return usagePercentage;
        }

        public String getStatus() {
            return status;
        }

        public boolean isExceeded() {
            return "EXCEEDED".equals(status);
        }

        public boolean isWarning() {
            return "WARNING".equals(status);
        }
    }
}
