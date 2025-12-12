/**
 * TrainerDAO.java
 * Data Access Object for Trainer entity - handles database operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.dao;

import gym.model.Trainer;
import gym.util.DatabaseConnection;
import gym.util.LoggerUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TrainerDAO - Implements CRUD operations for Trainer entity
 * Uses PreparedStatement for secure SQL execution
 */
public class TrainerDAO {

    // =========================================================================
    // SQL QUERIES
    // =========================================================================

    private static final String INSERT_TRAINER =
            "INSERT INTO trainers (first_name, last_name, email, phone, address, " +
                    "date_of_birth, gender, specialization, certification, hire_date, salary, status, notes) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_TRAINERS =
            "SELECT * FROM trainers ORDER BY created_at DESC";

    private static final String SELECT_ACTIVE_TRAINERS =
            "SELECT * FROM trainers WHERE status = 'active' ORDER BY first_name, last_name";

    private static final String SELECT_TRAINER_BY_ID =
            "SELECT * FROM trainers WHERE id = ?";

    private static final String UPDATE_TRAINER =
            "UPDATE trainers SET first_name = ?, last_name = ?, email = ?, phone = ?, " +
                    "address = ?, date_of_birth = ?, gender = ?, specialization = ?, " +
                    "certification = ?, hire_date = ?, salary = ?, status = ?, notes = ?, " +
                    "updated_at = CURRENT_TIMESTAMP WHERE id = ?";

    private static final String DELETE_TRAINER =
            "DELETE FROM trainers WHERE id = ?";

    private static final String SEARCH_TRAINERS =
            "SELECT * FROM trainers WHERE first_name LIKE ? OR last_name LIKE ? " +
                    "OR specialization LIKE ? OR email LIKE ? ORDER BY first_name, last_name";

    private static final String COUNT_TRAINERS =
            "SELECT COUNT(*) FROM trainers";

    private static final String COUNT_ACTIVE_TRAINERS =
            "SELECT COUNT(*) FROM trainers WHERE status = 'active'";

    // =========================================================================
    // DATABASE CONNECTION
    // =========================================================================

    private DatabaseConnection dbConnection;

    /**
     * Constructor - initializes database connection
     */
    public TrainerDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // =========================================================================
    // CREATE OPERATION
    // =========================================================================

    /**
     * Insert a new trainer into the database
     * @param trainer Trainer object to insert
     * @return Generated ID of the new trainer, or -1 if failed
     */
    public int insert(Trainer trainer) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(INSERT_TRAINER, Statement.RETURN_GENERATED_KEYS);

            pstmt.setString(1, trainer.getFirstName());
            pstmt.setString(2, trainer.getLastName());
            pstmt.setString(3, trainer.getEmail());
            pstmt.setString(4, trainer.getPhone());
            pstmt.setString(5, trainer.getAddress());
            pstmt.setString(6, trainer.getDateOfBirth() != null ?
                    trainer.getDateOfBirth().toString() : null);
            pstmt.setString(7, trainer.getGender());
            pstmt.setString(8, trainer.getSpecialization());
            pstmt.setString(9, trainer.getCertification());
            pstmt.setString(10, trainer.getHireDate() != null ?
                    trainer.getHireDate().toString() : null);
            pstmt.setDouble(11, trainer.getSalary());
            pstmt.setString(12, trainer.getStatus());
            pstmt.setString(13, trainer.getNotes());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    trainer.setId(generatedId);
                    LoggerUtil.logDatabaseOperation("CREATE", "trainers", generatedId);
                    return generatedId;
                }
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to insert trainer: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return -1;
    }

    // =========================================================================
    // READ OPERATIONS
    // =========================================================================

    /**
     * Get all trainers from the database
     * @return List of all trainers
     */
    public List<Trainer> findAll() {
        List<Trainer> trainers = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_ALL_TRAINERS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                trainers.add(mapResultSetToTrainer(rs));
            }

            LoggerUtil.debug("Retrieved " + trainers.size() + " trainers from database");

        } catch (SQLException e) {
            LoggerUtil.error("Failed to retrieve trainers: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return trainers;
    }

    /**
     * Get all active trainers
     * @return List of active trainers
     */
    public List<Trainer> findActive() {
        List<Trainer> trainers = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_ACTIVE_TRAINERS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                trainers.add(mapResultSetToTrainer(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to retrieve active trainers: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return trainers;
    }

    /**
     * Find trainer by ID
     * @param id Trainer ID
     * @return Trainer object or null if not found
     */
    public Trainer findById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_TRAINER_BY_ID);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToTrainer(rs);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find trainer by ID: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return null;
    }

    /**
     * Search trainers by keyword
     * @param keyword Search keyword
     * @return List of matching trainers
     */
    public List<Trainer> search(String keyword) {
        List<Trainer> trainers = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SEARCH_TRAINERS);
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                trainers.add(mapResultSetToTrainer(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to search trainers: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return trainers;
    }

    // =========================================================================
    // UPDATE OPERATION
    // =========================================================================

    /**
     * Update an existing trainer
     * @param trainer Trainer object with updated data
     * @return true if update successful
     */
    public boolean update(Trainer trainer) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(UPDATE_TRAINER);

            pstmt.setString(1, trainer.getFirstName());
            pstmt.setString(2, trainer.getLastName());
            pstmt.setString(3, trainer.getEmail());
            pstmt.setString(4, trainer.getPhone());
            pstmt.setString(5, trainer.getAddress());
            pstmt.setString(6, trainer.getDateOfBirth() != null ?
                    trainer.getDateOfBirth().toString() : null);
            pstmt.setString(7, trainer.getGender());
            pstmt.setString(8, trainer.getSpecialization());
            pstmt.setString(9, trainer.getCertification());
            pstmt.setString(10, trainer.getHireDate() != null ?
                    trainer.getHireDate().toString() : null);
            pstmt.setDouble(11, trainer.getSalary());
            pstmt.setString(12, trainer.getStatus());
            pstmt.setString(13, trainer.getNotes());
            pstmt.setInt(14, trainer.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("UPDATE", "trainers", trainer.getId());
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to update trainer: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    // =========================================================================
    // DELETE OPERATION
    // =========================================================================

    /**
     * Delete a trainer from the database
     * @param id Trainer ID to delete
     * @return true if deletion successful
     */
    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(DELETE_TRAINER);
            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("DELETE", "trainers", id);
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to delete trainer: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Get total count of trainers
     * @return Total number of trainers
     */
    public int count() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(COUNT_TRAINERS);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to count trainers: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0;
    }

    /**
     * Get count of active trainers
     * @return Number of active trainers
     */
    public int countActive() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(COUNT_ACTIVE_TRAINERS);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to count active trainers: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0;
    }

    /**
     * Map ResultSet to Trainer object
     * @param rs ResultSet from query
     * @return Trainer object
     * @throws SQLException if mapping fails
     */
    private Trainer mapResultSetToTrainer(ResultSet rs) throws SQLException {
        Trainer trainer = new Trainer();
        trainer.setId(rs.getInt("id"));
        trainer.setFirstName(rs.getString("first_name"));
        trainer.setLastName(rs.getString("last_name"));
        trainer.setEmail(rs.getString("email"));
        trainer.setPhone(rs.getString("phone"));
        trainer.setAddress(rs.getString("address"));

        String dobStr = rs.getString("date_of_birth");
        if (dobStr != null && !dobStr.isEmpty()) {
            trainer.setDateOfBirth(LocalDate.parse(dobStr));
        }

        trainer.setGender(rs.getString("gender"));
        trainer.setSpecialization(rs.getString("specialization"));
        trainer.setCertification(rs.getString("certification"));

        String hireDateStr = rs.getString("hire_date");
        if (hireDateStr != null && !hireDateStr.isEmpty()) {
            trainer.setHireDate(LocalDate.parse(hireDateStr));
        }

        trainer.setSalary(rs.getDouble("salary"));
        trainer.setStatus(rs.getString("status"));
        trainer.setNotes(rs.getString("notes"));

        // Parse timestamps
        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null) {
            trainer.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
        }

        String updatedAtStr = rs.getString("updated_at");
        if (updatedAtStr != null) {
            trainer.setUpdatedAt(LocalDateTime.parse(updatedAtStr.replace(" ", "T")));
        }

        return trainer;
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
