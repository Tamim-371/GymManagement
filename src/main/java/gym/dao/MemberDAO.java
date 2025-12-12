/**
 * MemberDAO.java
 * Data Access Object for Member entity - handles database operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.dao;

import gym.model.Member;
import gym.util.DatabaseConnection;
import gym.util.LoggerUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * MemberDAO - Implements CRUD operations for Member entity
 * Uses PreparedStatement for secure SQL execution
 */
public class MemberDAO {

    // =========================================================================
    // SQL QUERIES
    // =========================================================================

    private static final String INSERT_MEMBER =
            "INSERT INTO members (first_name, last_name, email, phone, address, date_of_birth, " +
                    "gender, emergency_contact, emergency_phone, membership_plan_id, trainer_id, " +
                    "join_date, expiry_date, status, photo_path, notes) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_MEMBERS =
            "SELECT m.*, mp.name as plan_name, " +
                    "t.first_name || ' ' || t.last_name as trainer_name " +
                    "FROM members m " +
                    "LEFT JOIN membership_plans mp ON m.membership_plan_id = mp.id " +
                    "LEFT JOIN trainers t ON m.trainer_id = t.id " +
                    "ORDER BY m.created_at DESC";

    private static final String SELECT_MEMBER_BY_ID =
            "SELECT m.*, mp.name as plan_name, " +
                    "t.first_name || ' ' || t.last_name as trainer_name " +
                    "FROM members m " +
                    "LEFT JOIN membership_plans mp ON m.membership_plan_id = mp.id " +
                    "LEFT JOIN trainers t ON m.trainer_id = t.id " +
                    "WHERE m.id = ?";

    private static final String SELECT_MEMBERS_BY_STATUS =
            "SELECT m.*, mp.name as plan_name, " +
                    "t.first_name || ' ' || t.last_name as trainer_name " +
                    "FROM members m " +
                    "LEFT JOIN membership_plans mp ON m.membership_plan_id = mp.id " +
                    "LEFT JOIN trainers t ON m.trainer_id = t.id " +
                    "WHERE m.status = ? ORDER BY m.created_at DESC";

    private static final String UPDATE_MEMBER =
            "UPDATE members SET first_name = ?, last_name = ?, email = ?, phone = ?, " +
                    "address = ?, date_of_birth = ?, gender = ?, emergency_contact = ?, " +
                    "emergency_phone = ?, membership_plan_id = ?, trainer_id = ?, " +
                    "expiry_date = ?, status = ?, photo_path = ?, notes = ?, " +
                    "updated_at = CURRENT_TIMESTAMP WHERE id = ?";

    private static final String DELETE_MEMBER =
            "DELETE FROM members WHERE id = ?";

    private static final String SEARCH_MEMBERS =
            "SELECT m.*, mp.name as plan_name, " +
                    "t.first_name || ' ' || t.last_name as trainer_name " +
                    "FROM members m " +
                    "LEFT JOIN membership_plans mp ON m.membership_plan_id = mp.id " +
                    "LEFT JOIN trainers t ON m.trainer_id = t.id " +
                    "WHERE m.first_name LIKE ? OR m.last_name LIKE ? OR m.email LIKE ? OR m.phone LIKE ? " +
                    "ORDER BY m.created_at DESC";

    private static final String SELECT_EXPIRING_MEMBERS =
            "SELECT m.*, mp.name as plan_name, " +
                    "t.first_name || ' ' || t.last_name as trainer_name " +
                    "FROM members m " +
                    "LEFT JOIN membership_plans mp ON m.membership_plan_id = mp.id " +
                    "LEFT JOIN trainers t ON m.trainer_id = t.id " +
                    "WHERE m.expiry_date BETWEEN date('now') AND date('now', '+7 days') " +
                    "AND m.status = 'active' ORDER BY m.expiry_date";

    private static final String SELECT_EXPIRED_MEMBERS =
            "SELECT m.*, mp.name as plan_name, " +
                    "t.first_name || ' ' || t.last_name as trainer_name " +
                    "FROM members m " +
                    "LEFT JOIN membership_plans mp ON m.membership_plan_id = mp.id " +
                    "LEFT JOIN trainers t ON m.trainer_id = t.id " +
                    "WHERE m.expiry_date < date('now') AND m.status = 'active'";

    private static final String COUNT_MEMBERS =
            "SELECT COUNT(*) FROM members";

    private static final String COUNT_ACTIVE_MEMBERS =
            "SELECT COUNT(*) FROM members WHERE status = 'active'";

    private static final String UPDATE_MEMBER_STATUS =
            "UPDATE members SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

    // =========================================================================
    // DATABASE CONNECTION
    // =========================================================================

    private DatabaseConnection dbConnection;

    /**
     * Constructor - initializes database connection
     */
    public MemberDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // =========================================================================
    // CREATE OPERATION
    // =========================================================================

    /**
     * Insert a new member into the database
     * @param member Member object to insert
     * @return Generated ID of the new member, or -1 if failed
     */
    public int insert(Member member) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(INSERT_MEMBER, Statement.RETURN_GENERATED_KEYS);

            pstmt.setString(1, member.getFirstName());
            pstmt.setString(2, member.getLastName());
            pstmt.setString(3, member.getEmail());
            pstmt.setString(4, member.getPhone());
            pstmt.setString(5, member.getAddress());
            pstmt.setString(6, member.getDateOfBirth() != null ?
                    member.getDateOfBirth().toString() : null);
            pstmt.setString(7, member.getGender());
            pstmt.setString(8, member.getEmergencyContact());
            pstmt.setString(9, member.getEmergencyPhone());
            pstmt.setInt(10, member.getMembershipPlanId());
            if (member.getTrainerId() != null) {
                pstmt.setInt(11, member.getTrainerId());
            } else {
                pstmt.setNull(11, Types.INTEGER);
            }
            pstmt.setString(12, member.getJoinDate() != null ?
                    member.getJoinDate().toString() : LocalDate.now().toString());
            pstmt.setString(13, member.getExpiryDate() != null ?
                    member.getExpiryDate().toString() : null);
            pstmt.setString(14, member.getStatus());
            pstmt.setString(15, member.getPhotoPath());
            pstmt.setString(16, member.getNotes());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    member.setId(generatedId);
                    LoggerUtil.logDatabaseOperation("CREATE", "members", generatedId);
                    return generatedId;
                }
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to insert member: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return -1;
    }

    // =========================================================================
    // READ OPERATIONS
    // =========================================================================

    /**
     * Get all members from the database
     * @return List of all members
     */
    public List<Member> findAll() {
        List<Member> members = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_ALL_MEMBERS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }

            LoggerUtil.debug("Retrieved " + members.size() + " members from database");

        } catch (SQLException e) {
            LoggerUtil.error("Failed to retrieve members: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return members;
    }

    /**
     * Find member by ID
     * @param id Member ID
     * @return Member object or null if not found
     */
    public Member findById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_MEMBER_BY_ID);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToMember(rs);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find member by ID: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return null;
    }

    /**
     * Find members by status
     * @param status Member status (active, inactive, expired, frozen)
     * @return List of members with specified status
     */
    public List<Member> findByStatus(String status) {
        List<Member> members = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_MEMBERS_BY_STATUS);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find members by status: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return members;
    }

    /**
     * Search members by keyword
     * @param keyword Search keyword
     * @return List of matching members
     */
    public List<Member> search(String keyword) {
        List<Member> members = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SEARCH_MEMBERS);
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to search members: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return members;
    }

    /**
     * Get members with expiring memberships (within 7 days)
     * @return List of members with expiring memberships
     */
    public List<Member> findExpiringMembers() {
        List<Member> members = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_EXPIRING_MEMBERS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find expiring members: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return members;
    }

    /**
     * Get members with expired memberships
     * @return List of members with expired memberships
     */
    public List<Member> findExpiredMembers() {
        List<Member> members = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_EXPIRED_MEMBERS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find expired members: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return members;
    }

    // =========================================================================
    // UPDATE OPERATION
    // =========================================================================

    /**
     * Update an existing member
     * @param member Member object with updated data
     * @return true if update successful
     */
    public boolean update(Member member) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(UPDATE_MEMBER);

            pstmt.setString(1, member.getFirstName());
            pstmt.setString(2, member.getLastName());
            pstmt.setString(3, member.getEmail());
            pstmt.setString(4, member.getPhone());
            pstmt.setString(5, member.getAddress());
            pstmt.setString(6, member.getDateOfBirth() != null ?
                    member.getDateOfBirth().toString() : null);
            pstmt.setString(7, member.getGender());
            pstmt.setString(8, member.getEmergencyContact());
            pstmt.setString(9, member.getEmergencyPhone());
            pstmt.setInt(10, member.getMembershipPlanId());
            if (member.getTrainerId() != null) {
                pstmt.setInt(11, member.getTrainerId());
            } else {
                pstmt.setNull(11, Types.INTEGER);
            }
            pstmt.setString(12, member.getExpiryDate() != null ?
                    member.getExpiryDate().toString() : null);
            pstmt.setString(13, member.getStatus());
            pstmt.setString(14, member.getPhotoPath());
            pstmt.setString(15, member.getNotes());
            pstmt.setInt(16, member.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("UPDATE", "members", member.getId());
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to update member: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    /**
     * Update member status only
     * @param memberId Member ID
     * @param status New status
     * @return true if update successful
     */
    public boolean updateStatus(int memberId, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(UPDATE_MEMBER_STATUS);
            pstmt.setString(1, status);
            pstmt.setInt(2, memberId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.info("Updated member " + memberId + " status to " + status);
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to update member status: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    // =========================================================================
    // DELETE OPERATION
    // =========================================================================

    /**
     * Delete a member from the database
     * @param id Member ID to delete
     * @return true if deletion successful
     */
    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(DELETE_MEMBER);
            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("DELETE", "members", id);
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to delete member: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Get total count of members
     * @return Total number of members
     */
    public int count() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(COUNT_MEMBERS);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to count members: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0;
    }

    /**
     * Get count of active members
     * @return Number of active members
     */
    public int countActive() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(COUNT_ACTIVE_MEMBERS);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to count active members: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0;
    }

    /**
     * Map ResultSet to Member object
     * @param rs ResultSet from query
     * @return Member object
     * @throws SQLException if mapping fails
     */
    private Member mapResultSetToMember(ResultSet rs) throws SQLException {
        Member member = new Member();
        member.setId(rs.getInt("id"));
        member.setFirstName(rs.getString("first_name"));
        member.setLastName(rs.getString("last_name"));
        member.setEmail(rs.getString("email"));
        member.setPhone(rs.getString("phone"));
        member.setAddress(rs.getString("address"));

        String dobStr = rs.getString("date_of_birth");
        if (dobStr != null && !dobStr.isEmpty()) {
            member.setDateOfBirth(LocalDate.parse(dobStr));
        }

        member.setGender(rs.getString("gender"));
        member.setEmergencyContact(rs.getString("emergency_contact"));
        member.setEmergencyPhone(rs.getString("emergency_phone"));
        member.setMembershipPlanId(rs.getInt("membership_plan_id"));

        int trainerId = rs.getInt("trainer_id");
        if (!rs.wasNull()) {
            member.setTrainerId(trainerId);
        }

        String joinDateStr = rs.getString("join_date");
        if (joinDateStr != null && !joinDateStr.isEmpty()) {
            member.setJoinDate(LocalDate.parse(joinDateStr));
        }

        String expiryDateStr = rs.getString("expiry_date");
        if (expiryDateStr != null && !expiryDateStr.isEmpty()) {
            member.setExpiryDate(LocalDate.parse(expiryDateStr));
        }

        member.setStatus(rs.getString("status"));
        member.setPhotoPath(rs.getString("photo_path"));
        member.setNotes(rs.getString("notes"));

        // Map joined data
        try {
            member.setMembershipPlanName(rs.getString("plan_name"));
            member.setTrainerName(rs.getString("trainer_name"));
        } catch (SQLException e) {
            // These columns might not exist in all queries
        }

        // Parse timestamps
        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null) {
            member.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
        }

        return member;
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
