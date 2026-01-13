package com.finance.dao;

import com.finance.exception.DatabaseException;
import com.finance.model.Budget;
import com.finance.model.Category;

import java.math.BigDecimal;
import java.sql.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Budget entity.
 * Demonstrates: DAO pattern, period-based queries
 */
public class BudgetDAO {
    private final DatabaseConnection dbConnection;
    private final CategoryDAO categoryDAO;

    public BudgetDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Create a new budget
     */
    public Budget create(Budget budget) {
        String sql = "INSERT INTO budgets (user_id, category_id, amount, budget_month, budget_year) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, budget.getUserId());

            if (budget.getCategoryId() != null) {
                stmt.setLong(2, budget.getCategoryId());
            } else {
                stmt.setNull(2, Types.BIGINT);
            }

            stmt.setBigDecimal(3, budget.getAmount());
            stmt.setInt(4, budget.getMonth());
            stmt.setInt(5, budget.getYear());

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    budget.setId(generatedKeys.getLong(1));
                }
            }

            // Load category
            if (budget.getCategoryId() != null) {
                categoryDAO.findById(budget.getCategoryId())
                        .ifPresent(budget::setCategory);
            }

            return budget;
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new DatabaseException("Budget already exists for this category and period");
            }
            throw new DatabaseException("create", "Failed to create budget", e);
        }
    }

    /**
     * Find budget by ID
     */
    public Optional<Budget> findById(Long id) {
        String sql = "SELECT b.*, c.name as category_name, c.icon as category_icon " +
                "FROM budgets b " +
                "LEFT JOIN categories c ON b.category_id = c.id " +
                "WHERE b.id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToBudget(rs));
                }
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("findById", "Failed to find budget", e);
        }
    }

    /**
     * Find budgets for a user in a specific month
     */
    public List<Budget> findByUserIdAndPeriod(Long userId, YearMonth period) {
        String sql = "SELECT b.*, c.name as category_name, c.icon as category_icon " +
                "FROM budgets b " +
                "LEFT JOIN categories c ON b.category_id = c.id " +
                "WHERE b.user_id = ? AND b.budget_month = ? AND b.budget_year = ? " +
                "ORDER BY c.name";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setInt(2, period.getMonthValue());
            stmt.setInt(3, period.getYear());

            List<Budget> budgets = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    budgets.add(mapResultSetToBudget(rs));
                }
            }

            return budgets;
        } catch (SQLException e) {
            throw new DatabaseException("findByUserIdAndPeriod", "Failed to find budgets", e);
        }
    }

    /**
     * Find budget for specific category and period
     */
    public Optional<Budget> findByCategoryAndPeriod(Long userId, Long categoryId, YearMonth period) {
        String sql = "SELECT b.*, c.name as category_name, c.icon as category_icon " +
                "FROM budgets b " +
                "LEFT JOIN categories c ON b.category_id = c.id " +
                "WHERE b.user_id = ? AND b.category_id = ? AND b.budget_month = ? AND b.budget_year = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setLong(2, categoryId);
            stmt.setInt(3, period.getMonthValue());
            stmt.setInt(4, period.getYear());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToBudget(rs));
                }
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("findByCategoryAndPeriod", "Failed to find budget", e);
        }
    }

    /**
     * Get all budgets for a user
     */
    public List<Budget> findByUserId(Long userId) {
        String sql = "SELECT b.*, c.name as category_name, c.icon as category_icon " +
                "FROM budgets b " +
                "LEFT JOIN categories c ON b.category_id = c.id " +
                "WHERE b.user_id = ? " +
                "ORDER BY b.budget_year DESC, b.budget_month DESC, c.name";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            List<Budget> budgets = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    budgets.add(mapResultSetToBudget(rs));
                }
            }

            return budgets;
        } catch (SQLException e) {
            throw new DatabaseException("findByUserId", "Failed to find budgets", e);
        }
    }

    /**
     * Get total budget for a period
     */
    public BigDecimal getTotalBudget(Long userId, YearMonth period) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM budgets WHERE user_id = ? AND budget_month = ? AND budget_year = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setInt(2, period.getMonthValue());
            stmt.setInt(3, period.getYear());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }

            return BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new DatabaseException("getTotalBudget", "Failed to get total budget", e);
        }
    }

    /**
     * Update budget
     */
    public Budget update(Budget budget) {
        String sql = "UPDATE budgets SET amount = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, budget.getAmount());
            stmt.setLong(2, budget.getId());

            stmt.executeUpdate();
            return budget;
        } catch (SQLException e) {
            throw new DatabaseException("update", "Failed to update budget", e);
        }
    }

    /**
     * Delete budget
     */
    public boolean delete(Long id) {
        String sql = "DELETE FROM budgets WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("delete", "Failed to delete budget", e);
        }
    }

    /**
     * Copy budgets from one month to another
     */
    public int copyBudgetsToNextMonth(Long userId, YearMonth fromPeriod, YearMonth toPeriod) {
        String sql = "INSERT INTO budgets (user_id, category_id, amount, budget_month, budget_year) " +
                "SELECT user_id, category_id, amount, ?, ? FROM budgets " +
                "WHERE user_id = ? AND budget_month = ? AND budget_year = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, toPeriod.getMonthValue());
            stmt.setInt(2, toPeriod.getYear());
            stmt.setLong(3, userId);
            stmt.setInt(4, fromPeriod.getMonthValue());
            stmt.setInt(5, fromPeriod.getYear());

            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("copyBudgetsToNextMonth", "Failed to copy budgets", e);
        }
    }

    private Budget mapResultSetToBudget(ResultSet rs) throws SQLException {
        Budget budget = new Budget();
        budget.setId(rs.getLong("id"));
        budget.setUserId(rs.getLong("user_id"));

        long categoryId = rs.getLong("category_id");
        if (!rs.wasNull()) {
            budget.setCategoryId(categoryId);

            // Map category if available
            try {
                String categoryName = rs.getString("category_name");
                if (categoryName != null) {
                    Category category = new Category();
                    category.setId(categoryId);
                    category.setName(categoryName);
                    category.setIcon(rs.getString("category_icon"));
                    budget.setCategory(category);
                }
            } catch (SQLException ignored) {
                // Category columns not in result set
            }
        }

        budget.setAmount(rs.getBigDecimal("amount"));
        budget.setMonth(rs.getInt("budget_month"));
        budget.setYear(rs.getInt("budget_year"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            budget.setCreatedAt(createdAt.toLocalDateTime());
        }

        return budget;
    }
}
