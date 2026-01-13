package com.finance.service;

import com.finance.dao.CategoryDAO;
import com.finance.dao.TransactionDAO;
import com.finance.dsa.datastructures.TransactionPriorityQueue;
import com.finance.dsa.sorting.QuickSort;
import com.finance.exception.FinanceException;
import com.finance.exception.InvalidTransactionException;
import com.finance.exception.ResourceNotFoundException;
import com.finance.model.Category;
import com.finance.model.Transaction;
import com.finance.model.TransactionType;
import com.finance.util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for transaction operations.
 * Demonstrates: Service layer, stream operations, DSA integration
 */
public class TransactionService {
    private final TransactionDAO transactionDAO;
    private final CategoryDAO categoryDAO;

    public TransactionService() {
        this.transactionDAO = new TransactionDAO();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Add a new transaction
     */
    public Transaction addTransaction(Long userId, Long categoryId, BigDecimal amount,
            TransactionType type, String description, LocalDate date)
            throws InvalidTransactionException {

        // Validate
        var amountResult = InputValidator.validateAmount(amount);
        if (amountResult.isInvalid()) {
            throw new InvalidTransactionException("amount", amount, amountResult.getErrorMessage());
        }

        var dateResult = InputValidator.validateDate(date);
        if (dateResult.isInvalid()) {
            throw new InvalidTransactionException("date", date, dateResult.getErrorMessage());
        }

        // Verify category exists
        Category category = categoryDAO.findById(categoryId)
                .orElseThrow(() -> new InvalidTransactionException("categoryId", categoryId, "Category not found"));

        // Create transaction
        Transaction transaction = Transaction.builder()
                .userId(userId)
                .categoryId(categoryId)
                .category(category)
                .amount(amount)
                .type(type)
                .description(description != null ? description.trim() : "")
                .date(date != null ? date : LocalDate.now())
                .build();

        return transactionDAO.create(transaction);
    }

    /**
     * Get transaction by ID
     */
    public Transaction getTransaction(Long id) throws ResourceNotFoundException {
        return transactionDAO.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));
    }

    /**
     * Get all transactions for user
     */
    public List<Transaction> getUserTransactions(Long userId) {
        return transactionDAO.findByUserId(userId);
    }

    /**
     * Get transactions for a specific month
     */
    public List<Transaction> getMonthlyTransactions(Long userId, YearMonth month) {
        return transactionDAO.findByUserIdAndMonth(userId, month);
    }

    /**
     * Get transactions for date range
     */
    public List<Transaction> getTransactionsByDateRange(Long userId, LocalDate start, LocalDate end) {
        return transactionDAO.findByDateRange(userId, start, end);
    }

    /**
     * Get recent transactions
     */
    public List<Transaction> getRecentTransactions(Long userId, int limit) {
        return transactionDAO.findRecentTransactions(userId, limit);
    }

    /**
     * Get transactions by category
     */
    public List<Transaction> getTransactionsByCategory(Long userId, Long categoryId) {
        return transactionDAO.findByCategoryId(userId, categoryId);
    }

    /**
     * Filter transactions by type (income or expense)
     */
    public List<Transaction> filterByType(List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(t -> t.getType() == type)
                .collect(Collectors.toList());
    }

    /**
     * Sort transactions using custom QuickSort
     */
    public void sortByAmount(List<Transaction> transactions, boolean descending) {
        Comparator<Transaction> comparator = descending
                ? Comparator.comparing(Transaction::getAmount).reversed()
                : Comparator.comparing(Transaction::getAmount);

        QuickSort<Transaction> sorter = new QuickSort<>(comparator);
        sorter.sort(transactions);
    }

    /**
     * Sort transactions by date
     */
    public void sortByDate(List<Transaction> transactions, boolean newestFirst) {
        Comparator<Transaction> comparator = newestFirst
                ? Comparator.comparing(Transaction::getTransactionDate).reversed()
                : Comparator.comparing(Transaction::getTransactionDate);

        QuickSort<Transaction> sorter = new QuickSort<>(comparator);
        sorter.sort(transactions);
    }

    /**
     * Get top N transactions by amount using Priority Queue
     */
    public List<Transaction> getTopTransactionsByAmount(Long userId, int n, TransactionType type) {
        List<Transaction> transactions = transactionDAO.findByUserId(userId);

        TransactionPriorityQueue pq = TransactionPriorityQueue.byAmountDescending();

        for (Transaction t : transactions) {
            if (t.getType() == type) {
                pq.insert(t);
            }
        }

        return pq.getTopN(n);
    }

    /**
     * Update transaction
     */
    public Transaction updateTransaction(Long id, Long categoryId, BigDecimal amount,
            String description, LocalDate date)
            throws ResourceNotFoundException, InvalidTransactionException {

        Transaction transaction = getTransaction(id);

        if (categoryId != null) {
            Category category = categoryDAO.findById(categoryId)
                    .orElseThrow(() -> new InvalidTransactionException("categoryId", categoryId, "Category not found"));
            transaction.setCategoryId(categoryId);
            transaction.setCategory(category);
        }

        if (amount != null) {
            var amountResult = InputValidator.validateAmount(amount);
            if (amountResult.isInvalid()) {
                throw new InvalidTransactionException("amount", amount, amountResult.getErrorMessage());
            }
            transaction.setAmount(amount);
        }

        if (description != null) {
            transaction.setDescription(description.trim());
        }

        if (date != null) {
            var dateResult = InputValidator.validateDate(date);
            if (dateResult.isInvalid()) {
                throw new InvalidTransactionException("date", date, dateResult.getErrorMessage());
            }
            transaction.setTransactionDate(date);
        }

        return transactionDAO.update(transaction);
    }

    /**
     * Delete transaction
     */
    public void deleteTransaction(Long id) throws FinanceException {
        if (!transactionDAO.delete(id)) {
            throw new FinanceException("Failed to delete transaction");
        }
    }

    /**
     * Get total income for month
     */
    public BigDecimal getTotalIncome(Long userId, YearMonth month) {
        return transactionDAO.getTotalIncome(userId, month);
    }

    /**
     * Get total expense for month
     */
    public BigDecimal getTotalExpense(Long userId, YearMonth month) {
        return transactionDAO.getTotalExpense(userId, month);
    }

    /**
     * Get net balance for month (income - expense)
     */
    public BigDecimal getNetBalance(Long userId, YearMonth month) {
        BigDecimal income = getTotalIncome(userId, month);
        BigDecimal expense = getTotalExpense(userId, month);
        return income.subtract(expense);
    }

    /**
     * Get transaction count
     */
    public int getTransactionCount(Long userId) {
        return transactionDAO.countByUserId(userId);
    }

    /**
     * Search transactions by description
     */
    public List<Transaction> searchByDescription(Long userId, String keyword) {
        return transactionDAO.findByUserId(userId).stream()
                .filter(t -> t.getDescription() != null &&
                        t.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Get expense by category for month
     */
    public BigDecimal getExpenseByCategory(Long userId, Long categoryId, YearMonth month) {
        return transactionDAO.getExpenseByCategory(userId, categoryId, month);
    }
}
