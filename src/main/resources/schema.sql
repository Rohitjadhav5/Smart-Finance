-- Smart Finance Database Schema
-- Demonstrates SQL DDL and database design

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    full_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Categories Table
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    type VARCHAR(20) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    icon VARCHAR(10),
    user_id BIGINT,
    is_default BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Transactions Table
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    type VARCHAR(20) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    description VARCHAR(255),
    transaction_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- Budgets Table (using quoted column names for reserved keywords)
CREATE TABLE IF NOT EXISTS budgets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category_id BIGINT,
    amount DECIMAL(15, 2) NOT NULL,
    budget_month INT NOT NULL CHECK (budget_month BETWEEN 1 AND 12),
    budget_year INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    UNIQUE (user_id, category_id, budget_month, budget_year)
);

-- Predictions Table (for storing prediction history)
CREATE TABLE IF NOT EXISTS predictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category_id BIGINT,
    predicted_amount DECIMAL(15, 2) NOT NULL,
    actual_amount DECIMAL(15, 2),
    pred_month INT NOT NULL,
    pred_year INT NOT NULL,
    algorithm VARCHAR(50) NOT NULL,
    accuracy_percentage DECIMAL(5, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_transactions_user_date ON transactions(user_id, transaction_date);
CREATE INDEX IF NOT EXISTS idx_transactions_category ON transactions(category_id);
CREATE INDEX IF NOT EXISTS idx_budgets_user_period ON budgets(user_id, budget_year, budget_month);

-- Insert default categories
INSERT INTO categories (name, type, icon, is_default) VALUES
    ('Salary', 'INCOME', '💰', TRUE),
    ('Freelance', 'INCOME', '💻', TRUE),
    ('Investment', 'INCOME', '📈', TRUE),
    ('Other Income', 'INCOME', '💵', TRUE),
    ('Food & Dining', 'EXPENSE', '🍔', TRUE),
    ('Transportation', 'EXPENSE', '🚗', TRUE),
    ('Shopping', 'EXPENSE', '🛒', TRUE),
    ('Entertainment', 'EXPENSE', '🎬', TRUE),
    ('Bills & Utilities', 'EXPENSE', '📱', TRUE),
    ('Healthcare', 'EXPENSE', '🏥', TRUE),
    ('Education', 'EXPENSE', '📚', TRUE),
    ('Travel', 'EXPENSE', '✈️', TRUE),
    ('Other Expense', 'EXPENSE', '💸', TRUE);
