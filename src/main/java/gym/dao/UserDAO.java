/**
 * UserDAO.java
 * Data Access Object for User entity - handles database operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.dao;

import gym.model.User;
import gym.util.DatabaseConnection;
import gym.util.LoggerUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * UserDAO - Implements CRUD operations for User entity
 * Uses PreparedStatement for secure SQL execution
 */
public class UserDAO {

    // =========================================================================
    // SQL QUERIES
    // =========================================================================

    private static final String INSERT_USER =
            "INSERT INTO users (username, password, full_name, role, email, phone, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_USERS =
            "SELECT * FROM users ORDER BY created_at DESC";

    private static final String SELECT_USER_BY_ID =
            "SELECT * FROM users WHERE id = ?";

    private static final String SELECT_USER_BY_USERNAME =
            "SELECT * FROM users WHERE username = ?";

    private static final String UPDATE_USER =
            "UPDATE users SET username = ?, password = ?, full_name = ?, role = ?, " +
                    "email = ?, phone = ?, is_active = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

    private static final String DELETE_USER =
            "DELETE FROM users WHERE id = ?";

    private static final String AUTHENTICATE_USER =
            "SELECT * FROM users WHERE username = ? AND password = ? AND is_active = 1";

    private static final String COUNT_USERS =
            "SELECT COUNT(*) FROM users";

    // =========================================================================
    // DATABASE CONNECTION
    // =========================================================================

    private DatabaseConnection dbConnection;

    /**
     * Constructor - initializes database connection
     */
    public UserDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // =========================================================================
    // CREATE OPERATION
    // =========================================================================

    /**
     * Insert a new user into the database
     * @param user User object to insert
     * @return Generated ID of the new user, or -1 if failed
     */
    public int insert(User user) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(INSERT_USER, Statement.RETURN_GENERATED_KEYS);

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getRole());
            pstmt.setString(5, user.getEmail());
            pstmt.setString(6, user.getPhone());
            pstmt.setInt(7, user.isActive() ? 1 : 0);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    user.setId(generatedId);
                    LoggerUtil.logDatabaseOperation("CREATE", "users", generatedId);
                    return generatedId;
                }
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to insert user: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return -1;
    }

    // =========================================================================
    // READ OPERATIONS
    // =========================================================================

    /**
     * Get all users from the database
     * @return List of all users
     */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_ALL_USERS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }

            LoggerUtil.debug("Retrieved " + users.size() + " users from database");

        } catch (SQLException e) {
            LoggerUtil.error("Failed to retrieve users: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return users;
    }

    /**
     * Find user by ID
     * @param id User ID
     * @return User object or null if not found
     */
    public User findById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_USER_BY_ID);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find user by ID: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return null;
    }

    /**
     * Find user by username
     * @param username Username
     * @return User object or null if not found
     */
    public User findByUsername(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_USER_BY_USERNAME);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find user by username: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return null;
    }

    // =========================================================================
    // UPDATE OPERATION
    // =========================================================================

    /**
     * Update an existing user
     * @param user User object with updated data
     * @return true if update successful
     */
    public boolean update(User user) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(UPDATE_USER);

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getRole());
            pstmt.setString(5, user.getEmail());
            pstmt.setString(6, user.getPhone());
            pstmt.setInt(7, user.isActive() ? 1 : 0);
            pstmt.setInt(8, user.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("UPDATE", "users", user.getId());
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to update user: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    // =========================================================================
    // DELETE OPERATION
    // =========================================================================

    /**
     * Delete a user from the database
     * @param id User ID to delete
     * @return true if deletion successful
     */
    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(DELETE_USER);
            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("DELETE", "users", id);
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to delete user: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    // =========================================================================
    // AUTHENTICATION
    // =========================================================================

    /**
     * Authenticate user with username and password
     * @param username Username
     * @param password Password
     * @return User object if authentication successful, null otherwise
     */
    public User authenticate(String username, String password) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(AUTHENTICATE_USER);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = mapResultSetToUser(rs);
                LoggerUtil.logUserLogin(username);
                return user;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Authentication failed: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return null;
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Get total count of users
     * @return Total number of users
     */
    public int count() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(COUNT_USERS);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to count users: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0;
    }

    /**
     * Check if username already exists
     * @param username Username to check
     * @return true if username exists
     */
    public boolean usernameExists(String username) {
        return findByUsername(username) != null;
    }

    /**
     * Map ResultSet to User object
     * @param rs ResultSet from query
     * @return User object
     * @throws SQLException if mapping fails
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setActive(rs.getInt("is_active") == 1);

        // Parse timestamps
        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null) {
            user.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
        }

        String updatedAtStr = rs.getString("updated_at");
        if (updatedAtStr != null) {
            user.setUpdatedAt(LocalDateTime.parse(updatedAtStr.replace(" ", "T")));
        }

        return user;
    }

    /**
     * Close database resources
     * @param rs ResultSet to close
     * @param pstmt PreparedStatement to close
     */
    private void closeResources(ResultSet rs, PreparedStatement pstmt) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
        } catch (SQLException e) {
            LoggerUtil.error("Error closing resources: " + e.getMessage());
        }
    }
}
