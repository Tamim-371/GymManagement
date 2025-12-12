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


public class AuthService {




    private UserDAO userDAO;


    private static Map<String, User> activeSessions = new HashMap<>();


    private static User currentUser;

    private static String currentSessionToken;


    public AuthService() {
        this.userDAO = new UserDAO();
    }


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

            User user = userDAO.authenticate(username.trim(), password);

            if (user != null) {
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


    public boolean isLoggedIn() {
        return currentUser != null && currentSessionToken != null;
    }


    public User getCurrentUser() {
        return currentUser;
    }


    public String getCurrentSessionToken() {
        return currentSessionToken;
    }


    private String generateSessionToken(String username) {
        return username + "_" + System.currentTimeMillis() + "_" +
                (int) (Math.random() * 10000);
    }


    public boolean validateSession(String token) {
        return token != null && activeSessions.containsKey(token);
    }


    public User getUserFromSession(String token) {
        return activeSessions.get(token);
    }


    public int getActiveSessionCount() {
        return activeSessions.size();
    }


    public void clearAllSessions() {
        activeSessions.clear();
        currentUser = null;
        currentSessionToken = null;
        LoggerUtil.info("All sessions cleared");
    }


    public Map<String, User> getActiveSessions() {
        return new HashMap<>(activeSessions);
    }


    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }


    public boolean isManager() {
        return currentUser != null && currentUser.isManager();
    }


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


    public boolean deleteUser(int userId) {
        if (!isAdmin()) {
            LoggerUtil.warning("Unauthorized attempt to delete user");
            return false;
        }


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
