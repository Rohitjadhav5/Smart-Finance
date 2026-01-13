package com.finance.dao;

import com.finance.exception.DatabaseException;
import com.finance.model.Category;
import com.finance.model.Transaction;
import com.finance.model.TransactionType;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Transaction entity.
 * Demonstrates: Complex queries, date handling, aggregations
 */
public class TransactionDAO {
    private final DatabaseConnection dbConnection;
    private final CategoryDAO categoryDAO;

    public TransactionDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Create a new transaction
     */
    public Transaction create(Transaction transaction) {
        String sql = "INSERT INTO transactions (user_id, category_id, amount, type, description, transaction_date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, transaction.getUserId());
            stmt.setLong(2, transaction.getCategoryId());
            stmt.setBigDecimal(3, transaction.getAmount());
            stmt.setString(4, transaction.getType().name());
            stmt.setString(5, transaction.getDescription());
            stmt.setDate(6, Date.valueOf(transaction.getTransactionDate()));

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    transaction.setId(generatedKeys.getLong(1));
                }
            }

            // Load category
            categoryDAO.findById(transaction.getCategoryId())
                    .ifPresent(transaction::setCategory);

            return transaction;
        } catch (SQLException e) {
            throw new DatabaseException("create", "Failed to create transaction", e);
        }
    }

    /**
     * Find transaction by ID
     */
    public Optional<Transaction> findById(Long id) {
        String sql = "SELECT t.*, c.name as category_name, c.icon as category_icon " +
                "FROM transactions t " +
                "LEFT JOIN categories c ON t.category_id = c.id " +
                "WHERE t.id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToTransaction(rs));
                }
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("findById", "Failed to find transaction", e);
        }
    }

    /**
     * Find transactions for a user
     */
    public List<Transaction> findByUserId(Long userId) {
        String sql = "SELECT t.*, c.name as category_name, c.icon as category_icon " +
                "FROM transactions t " +
                "LEFT JOIN categories c ON t.category_id = c.id " +
                "WHERE t.user_id = ? " +
                "ORDER BY t.transaction_date DESC, t.created_at DESC";

        return executeUserQuery(sql, userId);
    }

    /**
     * Find transactions for a user in a specific month
     */
    public List<Transaction> findByUserIdAndMonth(Long userId, YearMonth yearMonth) {
        String sql = "SELECT t.*, c.name as category_name, c.icon as category_icon " +
                "FROM transactions t " +
                "LEFT JOIN categories c ON t.category_id = c.id " +
                "WHERE t.user_id = ? AND YEAR(t.transaction_date) = ? AND MONTH(t.transaction_date) = ? " +
                "ORDER BY t.transaction_date DESC";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setInt(2, yearMonth.getYear());
            stmt.setInt(3, yearMonth.getMonthValue());

            List<Transaction> transactions = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }

            return transactions;
        } catch (SQLException e) {
            throw new DatabaseException("findByUserIdAndMonth", "Failed to find transactions", e);
        }
    }

    /**
     * Find transactions by date range
     */
    public List<Transaction> findByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT t.*, c.name as category_name, c.icon as category_icon " +
                "FROM transactions t " +
                "LEFT JOIN categories c ON t.category_id = c.id " +
                "WHERE t.user_id = ? AND t.transaction_date BETWEEN ? AND ? " +
                "ORDER BY t.transaction_date DESC";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));

            List<Transaction> transactions = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }

            return transactions;
        } catch (SQLException e) {
            throw new DatabaseException("findByDateRange", "Failed to find transactions", e);
        }
    }

    /**
     * Find transactions by category
     */
    public List<Transaction> findByCategoryId(Long userId, Long categoryId) {
        String sql = "SELECT t.*, c.name as category_name, c.icon as category_icon " +
                "FROM transactions t " +
                "LEFT JOIN categories c ON t.category_id = c.id " +
                "WHERE t.user_id = ? AND t.category_id = ? " +
                "ORDER BY t.transaction_date DESC";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setLong(2, categoryId);

            List<Transaction> transactions = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }

            return transactions;
        } catch (SQLException e) {
            throw new DatabaseException("findByCategoryId", "Failed to find transactions", e);
        }
    }

    /**
     * Get total income for a period
     */
    public BigDecimal getTotalIncome(Long userId, YearMonth yearMonth) {
        return getTotal(userId, yearMonth, TransactionType.INCOME);
    }

    /**
     * Get total expense for a period
     */
    public BigDecimal getTotalExpense(Long userId, YearMonth yearMonth) {
        return getTotal(userId, yearMonth, TransactionType.EXPENSE);
    }

    private BigDecimal getTotal(Long userId, YearMonth yearMonth, TransactionType type) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
                "WHERE user_id = ? AND type = ? AND YEAR(transaction_date) = ? AND MONTH(transaction_date) = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setString(2, type.name());
            stmt.setInt(3, yearMonth.getYear());
            stmt.setInt(4, yearMonth.getMonthValue());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }

            return BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new DatabaseException("getTotal", "Failed to calculate total", e);
        }
    }

    /**
     * Get expense total by category for a month
     */
    public BigDecimal getExpenseByCategory(Long userId, Long categoryId, YearMonth yearMonth) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
                "WHERE user_id = ? AND category_id = ? AND type = 'EXPENSE' " +
                "AND YEAR(transaction_date) = ? AND MONTH(transaction_date) = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setLong(2, categoryId);
            stmt.setInt(3, yearMonth.getYear());
            stmt.setInt(4, yearMonth.getMonthValue());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }

            return BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new DatabaseException("getExpenseByCategory", "Failed to get expense by category", e);
        }
    }

    /**
     * Get last N transactions
     */
    public List<Transaction> findRecentTransactions(Long userId, int limit) {
        String sql = "SELECT t.*, c.name as category_name, c.icon as category_icon " +
                "FROM transactions t " +
                "LEFT JOIN categories c ON t.category_id = c.id " +
                "WHERE t.user_id = ? " +
                "ORDER BY t.transaction_date DESC, t.created_at DESC " +
                "LIMIT ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setInt(2, limit);

            List<Transaction> transactions = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }

            return transactions;
        } catch (SQLException e) {
            throw new DatabaseException("findRecentTransactions", "Failed to find recent transactions", e);
        }
    }

    /**
     * Update transaction
     */
    public Transaction update(Transaction transaction) {
        String sql = "UPDATE transactions SET category_id = ?, amount = ?, type = ?, description = ?, transaction_date = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, transaction.getCategoryId());
            stmt.setBigDecimal(2, transaction.getAmount());
            stmt.setString(3, transaction.getType().name());
            stmt.setString(4, transaction.getDescription());
            stmt.setDate(5, Date.valueOf(transaction.getTransactionDate()));
            stmt.setLong(6, transaction.getId());

            stmt.executeUpdate();
            return transaction;
        } catch (SQLException e) {
            throw new DatabaseException("update", "Failed to update transaction", e);
        }
    }

    /**
     * Delete transaction
     */
    public boolean delete(Long id) {
        String sql = "DELETE FROM transactions WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("delete", "Failed to delete transaction", e);
        }
    }

    /**
     * Count transactions for user
     */
    public int countByUserId(Long userId) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE user_id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("countByUserId", "Failed to count transactions", e);
        }
    }

    private List<Transaction> executeUserQuery(String sql, Long userId) {
        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            List<Transaction> transactions = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }

            return transactions;
        } catch (SQLException e) {
            throw new DatabaseException("executeUserQuery", "Failed to execute query", e);
        }
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(rs.getLong("id"));
        transaction.setUserId(rs.getLong("user_id"));
        transaction.setCategoryId(rs.getLong("category_id"));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setType(TransactionType.valueOf(rs.getString("type")));
        transaction.setDescription(rs.getString("description"));
        transaction.setTransactionDate(rs.getDate("transaction_date").toLocalDate());

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            transaction.setCreatedAt(createdAt.toLocalDateTime());
        }

        // Map category if available
        try {
            String categoryName = rs.getString("category_name");
            if (categoryName != null) {
                Category category = new Category();
                category.setId(transaction.getCategoryId());
                category.setName(categoryName);
                category.setIcon(rs.getString("category_icon"));
                category.setType(transaction.getType());
                transaction.setCategory(category);
            }
        } catch (SQLException ignored) {
            // Category columns not in result set
        }

        return transaction;
    }
}
