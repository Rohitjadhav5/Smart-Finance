package com.finance.config;

import com.finance.dao.DatabaseConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

/**
 * Database configuration using the existing DatabaseConnection singleton.
 */
@Configuration
public class DatabaseConfig {

    @Bean
    public DatabaseConnection databaseConnection() {
        return DatabaseConnection.getInstance();
    }
}
