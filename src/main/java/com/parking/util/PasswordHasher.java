package com.parking.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * PasswordHasher provides secure password hashing using BCrypt algorithm.
 * Used for storing and verifying user passwords safely.
 */
public class PasswordHasher {
    private static final int LOG_ROUNDS = 10;

    /**
     * Hashes a password using BCrypt
     * @param password Plain text password
     * @return BCrypt hashed password
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(LOG_ROUNDS));
    }

    /**
     * Verifies a password against its BCrypt hash
     * @param password Plain text password to verify
     * @param hash BCrypt hash to compare against
     * @return true if password matches hash, false otherwise
     */
    public static boolean verifyPassword(String password, String hash) {
        if (password == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            System.err.println("Password verification failed: " + e.getMessage());
            return false;
        }
    }
}
