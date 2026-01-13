package com.finance.dao;

import com.finance.exception.DatabaseException;
import com.finance.model.Category;
import com.finance.model.TransactionType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Category entity.
 * Demonstrates: DAO pattern, enum handling in JDBC
 */
public class CategoryDAO {
    private final DatabaseConnection dbConnection;

    public CategoryDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Create a new category
     */
    public Category create(Category category) {
        String sql = "INSERT INTO categories (name, type, icon, user_id, is_default) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, category.getName());
            stmt.setString(2, category.getType().name());
            stmt.setString(3, category.getIcon());

            if (category.getUserId() != null) {
                stmt.setLong(4, category.getUserId());
            } else {
                stmt.setNull(4, Types.BIGINT);
            }

            stmt.setBoolean(5, category.isDefault());

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    category.setId(generatedKeys.getLong(1));
                }
            }

            return category;
        } catch (SQLException e) {
            throw new DatabaseException("create", "Failed to create category", e);
        }
    }

    /**
     * Find category by ID
     */
    public Optional<Category> findById(Long id) {
        String sql = "SELECT * FROM categories WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCategory(rs));
                }
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("findById", "Failed to find category", e);
        }
    }

    /**
     * Get all default categories
     */
    public List<Category> findDefaultCategories() {
        String sql = "SELECT * FROM categories WHERE is_default = TRUE ORDER BY type, name";
        return executeQuery(sql);
    }

    /**
     * Get categories for a user (including defaults)
     */
    public List<Category> findByUserId(Long userId) {
        String sql = "SELECT * FROM categories WHERE user_id = ? OR is_default = TRUE ORDER BY type, name";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            List<Category> categories = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapResultSetToCategory(rs));
                }
            }

            return categories;
        } catch (SQLException e) {
            throw new DatabaseException("findByUserId", "Failed to find categories for user", e);
        }
    }

    /**
     * Get categories by type
     */
    public List<Category> findByType(TransactionType type) {
        String sql = "SELECT * FROM categories WHERE type = ? AND is_default = TRUE ORDER BY name";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, type.name());

            List<Category> categories = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapResultSetToCategory(rs));
                }
            }

            return categories;
        } catch (SQLException e) {
            throw new DatabaseException("findByType", "Failed to find categories by type", e);
        }
    }

    /**
     * Get all categories
     */
    public List<Category> findAll() {
        String sql = "SELECT * FROM categories ORDER BY type, name";
        return executeQuery(sql);
    }

    /**
     * Update category
     */
    public Category update(Category category) {
        String sql = "UPDATE categories SET name = ?, type = ?, icon = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category.getName());
            stmt.setString(2, category.getType().name());
            stmt.setString(3, category.getIcon());
            stmt.setLong(4, category.getId());

            stmt.executeUpdate();
            return category;
        } catch (SQLException e) {
            throw new DatabaseException("update", "Failed to update category", e);
        }
    }

    /**
     * Delete category
     */
    public boolean delete(Long id) {
        String sql = "DELETE FROM categories WHERE id = ? AND is_default = FALSE";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("delete", "Failed to delete category", e);
        }
    }

    private List<Category> executeQuery(String sql) {
        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            List<Category> categories = new ArrayList<>();
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
            return categories;
        } catch (SQLException e) {
            throw new DatabaseException("executeQuery", "Failed to execute category query", e);
        }
    }

    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setId(rs.getLong("id"));
        category.setName(rs.getString("name"));
        category.setType(TransactionType.valueOf(rs.getString("type")));
        category.setIcon(rs.getString("icon"));

        long userId = rs.getLong("user_id");
        if (!rs.wasNull()) {
            category.setUserId(userId);
        }

        category.setDefault(rs.getBoolean("is_default"));
        return category;
    }
}
