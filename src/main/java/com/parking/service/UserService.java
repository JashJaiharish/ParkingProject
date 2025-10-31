package com.parking.service;

import com.parking.exception.AuthenticationException;
import com.parking.model.User;
import com.parking.repository.UserRepository;
import com.parking.util.PasswordHasher;

import java.sql.SQLException;

/**
 * UserService handles authentication and user management
 */
public class UserService {
    private final UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepository();
    }

    /**
     * Authenticates a user with username and password
     * @param username User's username
     * @param password User's password (plain text)
     * @return User object if authentication succeeds
     * @throws AuthenticationException if authentication fails
     */
    public User authenticate(String username, String password) throws AuthenticationException {
        try {
            if (username == null || username.trim().isEmpty()) {
                throw new AuthenticationException("Username cannot be empty");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new AuthenticationException("Password cannot be empty");
            }

            User user = userRepository.findByUsername(username);
            if (user == null) {
                throw new AuthenticationException("Invalid credentials");
            }

            if (!PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
                throw new AuthenticationException("Invalid credentials");
            }

            return user;
        } catch (SQLException e) {
            throw new AuthenticationException("Database error during authentication: " + e.getMessage());
        }
    }

    /**
     * Gets a user by ID
     */
    public User getUserById(int userId) throws SQLException {
        return userRepository.findById(userId);
    }

    /**
     * Gets a user by username
     */
    public User getUserByUsername(String username) throws SQLException {
        return userRepository.findByUsername(username);
    }

    /**
     * Creates a new user
     */
    public int createUser(String username, String password, String role) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role cannot be empty");
        }

        String passwordHash = PasswordHasher.hashPassword(password);
        User user = new User(username, passwordHash, role);
        return userRepository.create(user);
    }

    /**
     * Updates a user's password
     */
    public boolean updatePassword(int userId, String newPassword) throws SQLException {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        User user = userRepository.findById(userId);
        if (user == null) {
            return false;
        }

        String passwordHash = PasswordHasher.hashPassword(newPassword);
        user.setPasswordHash(passwordHash);
        return userRepository.update(user);
    }

    /**
     * Validates user role
     */
    public boolean isValidRole(String role) {
        return "ADMIN".equals(role) || "ATTENDANT".equals(role);
    }
}
