package com.parking.util;

import com.parking.model.User;

/**
 * SessionManager handles user session management.
 * Maintains the currently logged-in user information.
 */
public class SessionManager {
    private static SessionManager instance;
    private User currentUser;

    private SessionManager() {
        this.currentUser = null;
    }

    /**
     * Gets the singleton instance of SessionManager
     */
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Sets the currently logged-in user
     * @param user User object to set as current user
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /**
     * Gets the currently logged-in user
     * @return User object of the current user, or null if not logged in
     */
    public User getCurrentUser() {
        return this.currentUser;
    }

    /**
     * Checks if a user is currently logged in
     * @return true if a user is logged in, false otherwise
     */
    public boolean isLoggedIn() {
        return this.currentUser != null;
    }

    /**
     * Gets the role of the current user
     * @return Role string ('ADMIN' or 'ATTENDANT'), or null if not logged in
     */
    public String getCurrentUserRole() {
        if (currentUser == null) {
            return null;
        }
        return currentUser.getRole();
    }

    /**
     * Gets the username of the current user
     * @return Username of current user, or null if not logged in
     */
    public String getCurrentUsername() {
        if (currentUser == null) {
            return null;
        }
        return currentUser.getUsername();
    }

    /**
     * Logs out the current user and clears session
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Checks if current user is an admin
     * @return true if current user is admin, false otherwise
     */
    public boolean isAdmin() {
        if (currentUser == null) {
            return false;
        }
        return "ADMIN".equals(currentUser.getRole());
    }

    /**
     * Checks if current user is an attendant
     * @return true if current user is attendant, false otherwise
     */
    public boolean isAttendant() {
        if (currentUser == null) {
            return false;
        }
        return "ATTENDANT".equals(currentUser.getRole());
    }
}
