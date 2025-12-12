/**
 * AuthService.java
 * Service class for authentication and session management
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.service;

import gym.dao.UserDAO;
import gym.model.User;
import gym.util.LoggerUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * AuthService - Handles user authentication and session management
 * Uses HashMap (Collections Framework) for session storage
 */
public class AuthService {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    // Data Access Object
    private UserDAO userDAO;

    // HashMap to store active sessions (demonstrates Collections usage)
    private static Map<String, User> activeSessions = new HashMap<>();

    // Current logged-in user
    private static User currentUser;

    // Session token for current user
    private static String currentSessionToken;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - initializes DAO
     */
    public AuthService() {
        this.userDAO = new UserDAO();
    }

    // =========================================================================
    // AUTHENTICATION METHODS
    // =========================================================================

    /**
     * Authenticate user with username and password
     * @param username Username
     * @param password Password
     * @return User object if authentication successful, null otherwise
     */
    public User login(String username, String password) {
        try {
            // Validate input
            if (username == null || username.trim().isEmpty()) {
                LoggerUtil.warning("Login attempt with empty username");
                return null;
            }

            if (password == null || password.isEmpty()) {
                LoggerUtil.warning("Login attempt with empty password for user: " + username);
                return null;
            }

            // Authenticate against database
            User user = userDAO.authenticate(username.trim(), password);

            if (user != null) {
                // Create session
                String sessionToken = generateSessionToken(username);
                activeSessions.put(sessionToken, user);
                currentUser = user;
                currentSessionToken = sessionToken;

                LoggerUtil.info("User logged in successfully: " + username);
                return user;
            } else {
                LoggerUtil.warning("Failed login attempt for user: " + username);
            }

        } catch (Exception e) {
            LoggerUtil.error("Error during login: " + e.getMessage());
        }

        return null;
    }

    /**
     * Logout current user
     */
    public void logout() {
        if (currentUser != null) {
            String username = currentUser.getUsername();

            // Remove session
            if (currentSessionToken != null) {
                activeSessions.remove(currentSessionToken);
            }

            currentUser = null;
            currentSessionToken = null;

            LoggerUtil.logUserLogout(username);
        }
    }

    /**
     * Check if a user is currently logged in
     * @return true if user is logged in
     */
    public boolean isLoggedIn() {
        return currentUser != null && currentSessionToken != null;
    }

    /**
     * Get current logged-in user
     * @return Current User object or null
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Get current session token
     * @return Session token or null
     */
    public String getCurrentSessionToken() {
        return currentSessionToken;
    }

    // =========================================================================
    // SESSION MANAGEMENT (Using HashMap - Collections)
    // =========================================================================

    /**
     * Generate unique session token
     * @param username Username
     * @return Generated session token
     */
    private String generateSessionToken(String username) {
        return username + "_" + System.currentTimeMillis() + "_" +
                (int) (Math.random() * 10000);
    }

    /**
     * Validate session token
     * @param token Session token
     * @return true if valid
     */
    public boolean validateSession(String token) {
        return token != null && activeSessions.containsKey(token);
    }

    /**
     * Get user from session token
     * @param token Session token
     * @return User object or null
     */
    public User getUserFromSession(String token) {
        return activeSessions.get(token);
    }

    /**
     * Get count of active sessions
     * @return Number of active sessions
     */
    public int getActiveSessionCount() {
        return activeSessions.size();
    }

    /**
     * Clear all sessions (for admin use)
     */
    public void clearAllSessions() {
        activeSessions.clear();
        currentUser = null;
        currentSessionToken = null;
        LoggerUtil.info("All sessions cleared");
    }

    /**
     * Get all active sessions (for admin use)
     * @return Map of active sessions
     */
    public Map<String, User> getActiveSessions() {
        return new HashMap<>(activeSessions);
    }

    // =========================================================================
    // AUTHORIZATION METHODS
    // =========================================================================

    /**
     * Check if current user is admin
     * @return true if admin
     */
    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    /**
     * Check if current user is manager or admin
     * @return true if manager or admin
     */
    public boolean isManager() {
        return currentUser != null && currentUser.isManager();
    }

    /**
     * Check if current user has permission for action
     * @param requiredRole Required role (admin, manager, staff)
     * @return true if user has permission
     */
    public boolean hasPermission(String requiredRole) {
        if (currentUser == null) {
            return false;
        }

        String userRole = currentUser.getRole().toLowerCase();

        switch (requiredRole.toLowerCase()) {
            case "admin":
                return userRole.equals("admin");
            case "manager":
                return userRole.equals("admin") || userRole.equals("manager");
            case "staff":
                return true; // All logged-in users have staff permission
            default:
                return false;
        }
    }

    // =========================================================================
    // USER MANAGEMENT
    // =========================================================================

    /**
     * Change password for current user
     * @param oldPassword Old password
     * @param newPassword New password
     * @return true if password changed successfully
     */
    public boolean changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) {
            return false;
        }

        try {
            // Verify old password
            if (!currentUser.getPassword().equals(oldPassword)) {
                LoggerUtil.warning("Password change failed - incorrect old password");
                return false;
            }

            // Update password
            currentUser.setPassword(newPassword);
            boolean success = userDAO.update(currentUser);

            if (success) {
                LoggerUtil.info("Password changed for user: " + currentUser.getUsername());
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error changing password: " + e.getMessage());
            return false;
        }
    }

    /**
     * Create new user (admin only)
     * @param user User object to create
     * @return Generated user ID or -1 if failed
     */
    public int createUser(User user) {
        if (!isAdmin()) {
            LoggerUtil.warning("Unauthorized attempt to create user");
            return -1;
        }

        try {
            // Check if username exists
            if (userDAO.usernameExists(user.getUsername())) {
                LoggerUtil.warning("Username already exists: " + user.getUsername());
                return -1;
            }

            return userDAO.insert(user);

        } catch (Exception e) {
            LoggerUtil.error("Error creating user: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Delete user (admin only)
     * @param userId User ID to delete
     * @return true if deletion successful
     */
    public boolean deleteUser(int userId) {
        if (!isAdmin()) {
            LoggerUtil.warning("Unauthorized attempt to delete user");
            return false;
        }

        // Prevent deleting own account
        if (currentUser != null && currentUser.getId() == userId) {
            LoggerUtil.warning("Cannot delete own account");
            return false;
        }

        try {
            return userDAO.delete(userId);
        } catch (Exception e) {
            LoggerUtil.error("Error deleting user: " + e.getMessage());
            return false;
        }
    }
}
