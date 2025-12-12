/**
 * MembershipPlanDAO.java
 * Data Access Object for MembershipPlan entity - handles database operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.dao;

import gym.model.MembershipPlan;
import gym.util.DatabaseConnection;
import gym.util.LoggerUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * MembershipPlanDAO - Implements CRUD operations for MembershipPlan entity
 * Uses PreparedStatement for secure SQL execution
 */
public class MembershipPlanDAO {

    // =========================================================================
    // SQL QUERIES
    // =========================================================================

    private static final String INSERT_PLAN =
            "INSERT INTO membership_plans (name, description, duration_months, price, " +
                    "features, max_freeze_days, guest_passes, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_PLANS =
            "SELECT * FROM membership_plans ORDER BY price ASC";

    private static final String SELECT_ACTIVE_PLANS =
            "SELECT * FROM membership_plans WHERE status = 'active' ORDER BY price ASC";

    private static final String SELECT_PLAN_BY_ID =
            "SELECT * FROM membership_plans WHERE id = ?";

    private static final String UPDATE_PLAN =
            "UPDATE membership_plans SET name = ?, description = ?, duration_months = ?, " +
                    "price = ?, features = ?, max_freeze_days = ?, guest_passes = ?, status = ?, " +
                    "updated_at = CURRENT_TIMESTAMP WHERE id = ?";

    private static final String DELETE_PLAN =
            "DELETE FROM membership_plans WHERE id = ?";

    private static final String COUNT_PLANS =
            "SELECT COUNT(*) FROM membership_plans";

    private static final String COUNT_ACTIVE_PLANS =
            "SELECT COUNT(*) FROM membership_plans WHERE status = 'active'";

    // =========================================================================
    // DATABASE CONNECTION
    // =========================================================================

    private DatabaseConnection dbConnection;

    /**
     * Constructor - initializes database connection
     */
    public MembershipPlanDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // =========================================================================
    // CREATE OPERATION
    // =========================================================================

    /**
     * Insert a new membership plan into the database
     * @param plan MembershipPlan object to insert
     * @return Generated ID of the new plan, or -1 if failed
     */
    public int insert(MembershipPlan plan) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(INSERT_PLAN, Statement.RETURN_GENERATED_KEYS);

            pstmt.setString(1, plan.getName());
            pstmt.setString(2, plan.getDescription());
            pstmt.setInt(3, plan.getDurationMonths());
            pstmt.setDouble(4, plan.getPrice());
            pstmt.setString(5, plan.getFeatures());
            pstmt.setInt(6, plan.getMaxFreezeDays());
            pstmt.setInt(7, plan.getGuestPasses());
            pstmt.setString(8, plan.getStatus());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    plan.setId(generatedId);
                    LoggerUtil.logDatabaseOperation("CREATE", "membership_plans", generatedId);
                    return generatedId;
                }
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to insert membership plan: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return -1;
    }

    // =========================================================================
    // READ OPERATIONS
    // =========================================================================

    /**
     * Get all membership plans from the database
     * @return List of all membership plans
     */
    public List<MembershipPlan> findAll() {
        List<MembershipPlan> plans = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_ALL_PLANS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                plans.add(mapResultSetToPlan(rs));
            }

            LoggerUtil.debug("Retrieved " + plans.size() + " membership plans from database");

        } catch (SQLException e) {
            LoggerUtil.error("Failed to retrieve membership plans: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return plans;
    }

    /**
     * Get all active membership plans
     * @return List of active membership plans
     */
    public List<MembershipPlan> findActive() {
        List<MembershipPlan> plans = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_ACTIVE_PLANS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                plans.add(mapResultSetToPlan(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to retrieve active membership plans: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return plans;
    }

    /**
     * Find membership plan by ID
     * @param id Plan ID
     * @return MembershipPlan object or null if not found
     */
    public MembershipPlan findById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_PLAN_BY_ID);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToPlan(rs);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find membership plan by ID: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return null;
    }

    // =========================================================================
    // UPDATE OPERATION
    // =========================================================================

    /**
     * Update an existing membership plan
     * @param plan MembershipPlan object with updated data
     * @return true if update successful
     */
    public boolean update(MembershipPlan plan) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(UPDATE_PLAN);

            pstmt.setString(1, plan.getName());
            pstmt.setString(2, plan.getDescription());
            pstmt.setInt(3, plan.getDurationMonths());
            pstmt.setDouble(4, plan.getPrice());
            pstmt.setString(5, plan.getFeatures());
            pstmt.setInt(6, plan.getMaxFreezeDays());
            pstmt.setInt(7, plan.getGuestPasses());
            pstmt.setString(8, plan.getStatus());
            pstmt.setInt(9, plan.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("UPDATE", "membership_plans", plan.getId());
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to update membership plan: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    // =========================================================================
    // DELETE OPERATION
    // =========================================================================

    /**
     * Delete a membership plan from the database
     * @param id Plan ID to delete
     * @return true if deletion successful
     */
    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(DELETE_PLAN);
            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("DELETE", "membership_plans", id);
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to delete membership plan: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Get total count of membership plans
     * @return Total number of plans
     */
    public int count() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(COUNT_PLANS);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to count membership plans: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0;
    }

    /**
     * Get count of active membership plans
     * @return Number of active plans
     */
    public int countActive() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(COUNT_ACTIVE_PLANS);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to count active membership plans: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0;
    }

    /**
     * Map ResultSet to MembershipPlan object
     * @param rs ResultSet from query
     * @return MembershipPlan object
     * @throws SQLException if mapping fails
     */
    private MembershipPlan mapResultSetToPlan(ResultSet rs) throws SQLException {
        MembershipPlan plan = new MembershipPlan();
        plan.setId(rs.getInt("id"));
        plan.setName(rs.getString("name"));
        plan.setDescription(rs.getString("description"));
        plan.setDurationMonths(rs.getInt("duration_months"));
        plan.setPrice(rs.getDouble("price"));
        plan.setFeatures(rs.getString("features"));
        plan.setMaxFreezeDays(rs.getInt("max_freeze_days"));
        plan.setGuestPasses(rs.getInt("guest_passes"));
        plan.setStatus(rs.getString("status"));

        // Parse timestamps
        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null) {
            plan.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
        }

        String updatedAtStr = rs.getString("updated_at");
        if (updatedAtStr != null) {
            plan.setUpdatedAt(LocalDateTime.parse(updatedAtStr.replace(" ", "T")));
        }

        return plan;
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
