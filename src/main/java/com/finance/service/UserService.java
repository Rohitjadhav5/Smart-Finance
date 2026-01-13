package com.finance.service;

import com.finance.dao.UserDAO;
import com.finance.exception.FinanceException;
import com.finance.exception.ResourceNotFoundException;
import com.finance.model.User;
import com.finance.util.InputValidator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

/**
 * Service for user management and authentication.
 * Demonstrates: Service layer pattern, password hashing, validation
 */
public class UserService {
    private final UserDAO userDAO;
    private User currentUser;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Register a new user
     */
    public User register(String username, String password, String email, String fullName) throws FinanceException {
        // Validate inputs
        var usernameResult = InputValidator.validateUsername(username);
        if (usernameResult.isInvalid()) {
            throw new FinanceException(usernameResult.getErrorMessage());
        }

        var passwordResult = InputValidator.validatePassword(password);
        if (passwordResult.isInvalid()) {
            throw new FinanceException(passwordResult.getErrorMessage());
        }

        var emailResult = InputValidator.validateEmail(email);
        if (emailResult.isInvalid()) {
            throw new FinanceException(emailResult.getErrorMessage());
        }

        // Check if username exists
        if (userDAO.usernameExists(username)) {
            throw new FinanceException("Username already exists");
        }

        // Create user
        String passwordHash = hashPassword(password);
        User user = User.builder()
                .username(username)
                .passwordHash(passwordHash)
                .email(email)
                .fullName(fullName)
                .build();

        return userDAO.create(user);
    }

    /**
     * Authenticate user and return session
     */
    public User login(String username, String password) throws FinanceException {
        if (username == null || username.isEmpty()) {
            throw new FinanceException("Username is required");
        }
        if (password == null || password.isEmpty()) {
            throw new FinanceException("Password is required");
        }

        String passwordHash = hashPassword(password);
        Optional<User> user = userDAO.authenticate(username, passwordHash);

        if (user.isEmpty()) {
            throw new FinanceException("Invalid username or password");
        }

        this.currentUser = user.get();
        return currentUser;
    }

    /**
     * Get currently logged in user
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Logout current user
     */
    public void logout() {
        currentUser = null;
    }

    /**
     * Get user by ID
     */
    public User findById(Long id) throws ResourceNotFoundException {
        return userDAO.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    /**
     * Update user profile
     */
    public User updateProfile(String email, String fullName) throws FinanceException, ResourceNotFoundException {
        if (currentUser == null) {
            throw new FinanceException("Not logged in");
        }

        var emailResult = InputValidator.validateEmail(email);
        if (emailResult.isInvalid()) {
            throw new FinanceException(emailResult.getErrorMessage());
        }

        currentUser.setEmail(email);
        currentUser.setFullName(fullName);
        return userDAO.update(currentUser);
    }

    /**
     * Change password
     */
    public void changePassword(String oldPassword, String newPassword)
            throws FinanceException, ResourceNotFoundException {
        if (currentUser == null) {
            throw new FinanceException("Not logged in");
        }

        // Verify old password
        String oldHash = hashPassword(oldPassword);
        if (!oldHash.equals(currentUser.getPasswordHash())) {
            throw new FinanceException("Current password is incorrect");
        }

        var passwordResult = InputValidator.validatePassword(newPassword);
        if (passwordResult.isInvalid()) {
            throw new FinanceException(passwordResult.getErrorMessage());
        }

        currentUser.setPasswordHash(hashPassword(newPassword));
        userDAO.update(currentUser);
    }

    /**
     * Delete user account
     */
    public void deleteAccount() throws FinanceException {
        if (currentUser == null) {
            throw new FinanceException("Not logged in");
        }

        userDAO.delete(currentUser.getId());
        currentUser = null;
    }

    /**
     * Hash password using SHA-256
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
