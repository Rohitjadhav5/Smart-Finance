package com.finance.dao;

import com.finance.exception.DatabaseException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Database connection manager using HikariCP connection pool.
 * Demonstrates: Singleton pattern, connection pooling, resource management
 */
public class DatabaseConnection {
    private static volatile DatabaseConnection instance;
    private final HikariDataSource dataSource;

    private static final String PROPERTIES_FILE = "/application.properties";
    private static final String SCHEMA_FILE = "/schema.sql";

    private DatabaseConnection() {
        Properties props = loadProperties();

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(props.getProperty("db.url", "jdbc:h2:./data/finance_db"));
        config.setUsername(props.getProperty("db.username", "sa"));
        config.setPassword(props.getProperty("db.password", ""));
        config.setDriverClassName(props.getProperty("db.driver", "org.h2.Driver"));

        // Connection pool settings
        config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.size", "10")));
        config.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.timeout", "30000")));
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);

        // Performance optimizations
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        this.dataSource = new HikariDataSource(config);

        // Initialize schema
        initializeSchema();
    }

    /**
     * Get singleton instance (double-checked locking)
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Get a connection from the pool
     */
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Load properties from file
     */
    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = getClass().getResourceAsStream(PROPERTIES_FILE)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load properties file, using defaults");
        }
        return props;
    }

    /**
     * Initialize database schema
     */
    private void initializeSchema() {
        try (InputStream is = getClass().getResourceAsStream(SCHEMA_FILE)) {
            if (is == null) {
                System.err.println("Warning: Schema file not found");
                return;
            }

            String schema = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            try (Connection conn = getConnection();
                    Statement stmt = conn.createStatement()) {

                // Split and execute each statement
                for (String sql : schema.split(";")) {
                    String trimmed = sql.trim();
                    if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                        try {
                            stmt.execute(trimmed);
                        } catch (SQLException e) {
                            // Ignore errors for IF NOT EXISTS statements
                            if (!e.getMessage().contains("already exists")) {
                                System.err.println("Warning: " + e.getMessage());
                            }
                        }
                    }
                }
            }
        } catch (IOException | SQLException e) {
            throw new DatabaseException("Failed to initialize database schema", e);
        }
    }

    /**
     * Close the connection pool
     */
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
        instance = null;
    }

    /**
     * Check if connection pool is active
     */
    public boolean isActive() {
        return dataSource != null && !dataSource.isClosed();
    }

    /**
     * Get pool statistics for monitoring
     */
    public String getPoolStats() {
        return String.format("Pool Stats: Active=%d, Idle=%d, Total=%d, Waiting=%d",
                dataSource.getHikariPoolMXBean().getActiveConnections(),
                dataSource.getHikariPoolMXBean().getIdleConnections(),
                dataSource.getHikariPoolMXBean().getTotalConnections(),
                dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection());
    }
}
