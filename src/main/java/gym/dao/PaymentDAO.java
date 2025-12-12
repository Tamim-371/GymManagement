/**
 * PaymentDAO.java
 * Data Access Object for Payment entity - handles database operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.dao;

import gym.model.Payment;
import gym.util.DatabaseConnection;
import gym.util.LoggerUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * PaymentDAO - Implements CRUD operations for Payment entity
 * Uses PreparedStatement for secure SQL execution
 */
public class PaymentDAO {

    // =========================================================================
    // SQL QUERIES
    // =========================================================================

    private static final String INSERT_PAYMENT =
            "INSERT INTO payments (member_id, amount, payment_date, payment_method, " +
                    "transaction_id, description, receipt_number, status, processed_by) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_PAYMENTS =
            "SELECT p.*, m.first_name || ' ' || m.last_name as member_name, " +
                    "u.full_name as processed_by_name " +
                    "FROM payments p " +
                    "LEFT JOIN members m ON p.member_id = m.id " +
                    "LEFT JOIN users u ON p.processed_by = u.id " +
                    "ORDER BY p.payment_date DESC";

    private static final String SELECT_PAYMENT_BY_ID =
            "SELECT p.*, m.first_name || ' ' || m.last_name as member_name, " +
                    "u.full_name as processed_by_name " +
                    "FROM payments p " +
                    "LEFT JOIN members m ON p.member_id = m.id " +
                    "LEFT JOIN users u ON p.processed_by = u.id " +
                    "WHERE p.id = ?";

    private static final String SELECT_PAYMENTS_BY_MEMBER =
            "SELECT p.*, m.first_name || ' ' || m.last_name as member_name, " +
                    "u.full_name as processed_by_name " +
                    "FROM payments p " +
                    "LEFT JOIN members m ON p.member_id = m.id " +
                    "LEFT JOIN users u ON p.processed_by = u.id " +
                    "WHERE p.member_id = ? ORDER BY p.payment_date DESC";

    private static final String SELECT_PAYMENTS_BY_DATE_RANGE =
            "SELECT p.*, m.first_name || ' ' || m.last_name as member_name, " +
                    "u.full_name as processed_by_name " +
                    "FROM payments p " +
                    "LEFT JOIN members m ON p.member_id = m.id " +
                    "LEFT JOIN users u ON p.processed_by = u.id " +
                    "WHERE date(p.payment_date) BETWEEN ? AND ? " +
                    "ORDER BY p.payment_date DESC";

    private static final String UPDATE_PAYMENT =
            "UPDATE payments SET member_id = ?, amount = ?, payment_method = ?, " +
                    "transaction_id = ?, description = ?, receipt_number = ?, status = ? WHERE id = ?";

    private static final String DELETE_PAYMENT =
            "DELETE FROM payments WHERE id = ?";

    private static final String COUNT_PAYMENTS =
            "SELECT COUNT(*) FROM payments";

    private static final String SUM_PAYMENTS =
            "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE status = 'completed'";

    private static final String SUM_PAYMENTS_BY_DATE_RANGE =
            "SELECT COALESCE(SUM(amount), 0) FROM payments " +
                    "WHERE status = 'completed' AND date(payment_date) BETWEEN ? AND ?";

    private static final String SELECT_RECENT_PAYMENTS =
            "SELECT p.*, m.first_name || ' ' || m.last_name as member_name, " +
                    "u.full_name as processed_by_name " +
                    "FROM payments p " +
                    "LEFT JOIN members m ON p.member_id = m.id " +
                    "LEFT JOIN users u ON p.processed_by = u.id " +
                    "ORDER BY p.payment_date DESC LIMIT ?";

    // =========================================================================
    // DATABASE CONNECTION
    // =========================================================================

    private DatabaseConnection dbConnection;

    /**
     * Constructor - initializes database connection
     */
    public PaymentDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // =========================================================================
    // CREATE OPERATION
    // =========================================================================

    /**
     * Insert a new payment into the database
     * @param payment Payment object to insert
     * @return Generated ID of the new payment, or -1 if failed
     */
    public int insert(Payment payment) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(INSERT_PAYMENT, Statement.RETURN_GENERATED_KEYS);

            pstmt.setInt(1, payment.getMemberId());
            pstmt.setDouble(2, payment.getAmount());
            pstmt.setString(3, payment.getPaymentDate() != null ?
                    payment.getPaymentDate().toString().replace("T", " ") :
                    LocalDateTime.now().toString().replace("T", " "));
            pstmt.setString(4, payment.getPaymentMethod());
            pstmt.setString(5, payment.getTransactionId());
            pstmt.setString(6, payment.getDescription());
            pstmt.setString(7, payment.getReceiptNumber());
            pstmt.setString(8, payment.getStatus());
            if (payment.getProcessedBy() != null) {
                pstmt.setInt(9, payment.getProcessedBy());
            } else {
                pstmt.setNull(9, Types.INTEGER);
            }

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    payment.setId(generatedId);
                    LoggerUtil.logDatabaseOperation("CREATE", "payments", generatedId);
                    return generatedId;
                }
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to insert payment: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return -1;
    }

    // =========================================================================
    // READ OPERATIONS
    // =========================================================================

    /**
     * Get all payments from the database
     * @return List of all payments
     */
    public List<Payment> findAll() {
        List<Payment> payments = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_ALL_PAYMENTS);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }

            LoggerUtil.debug("Retrieved " + payments.size() + " payments from database");

        } catch (SQLException e) {
            LoggerUtil.error("Failed to retrieve payments: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return payments;
    }

    /**
     * Find payment by ID
     * @param id Payment ID
     * @return Payment object or null if not found
     */
    public Payment findById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_PAYMENT_BY_ID);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find payment by ID: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return null;
    }

    /**
     * Find payments by member ID
     * @param memberId Member ID
     * @return List of payments for the member
     */
    public List<Payment> findByMemberId(int memberId) {
        List<Payment> payments = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_PAYMENTS_BY_MEMBER);
            pstmt.setInt(1, memberId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find payments by member: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return payments;
    }

    /**
     * Find payments within a date range
     * @param startDate Start date (yyyy-MM-dd)
     * @param endDate End date (yyyy-MM-dd)
     * @return List of payments in the date range
     */
    public List<Payment> findByDateRange(String startDate, String endDate) {
        List<Payment> payments = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_PAYMENTS_BY_DATE_RANGE);
            pstmt.setString(1, startDate);
            pstmt.setString(2, endDate);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find payments by date range: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return payments;
    }

    /**
     * Get recent payments
     * @param limit Number of payments to retrieve
     * @return List of recent payments
     */
    public List<Payment> findRecent(int limit) {
        List<Payment> payments = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_RECENT_PAYMENTS);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to find recent payments: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return payments;
    }

    // =========================================================================
    // UPDATE OPERATION
    // =========================================================================

    /**
     * Update an existing payment
     * @param payment Payment object with updated data
     * @return true if update successful
     */
    public boolean update(Payment payment) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(UPDATE_PAYMENT);

            pstmt.setInt(1, payment.getMemberId());
            pstmt.setDouble(2, payment.getAmount());
            pstmt.setString(3, payment.getPaymentMethod());
            pstmt.setString(4, payment.getTransactionId());
            pstmt.setString(5, payment.getDescription());
            pstmt.setString(6, payment.getReceiptNumber());
            pstmt.setString(7, payment.getStatus());
            pstmt.setInt(8, payment.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("UPDATE", "payments", payment.getId());
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to update payment: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    // =========================================================================
    // DELETE OPERATION
    // =========================================================================

    /**
     * Delete a payment from the database
     * @param id Payment ID to delete
     * @return true if deletion successful
     */
    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(DELETE_PAYMENT);
            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                LoggerUtil.logDatabaseOperation("DELETE", "payments", id);
                return true;
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to delete payment: " + e.getMessage());
        } finally {
            closeResources(null, pstmt);
        }

        return false;
    }

    // =========================================================================
    // AGGREGATE METHODS
    // =========================================================================

    /**
     * Get total count of payments
     * @return Total number of payments
     */
    public int count() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(COUNT_PAYMENTS);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to count payments: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0;
    }

    /**
     * Get total revenue (sum of completed payments)
     * @return Total revenue amount
     */
    public double getTotalRevenue() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SUM_PAYMENTS);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to calculate total revenue: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0.0;
    }

    /**
     * Get revenue for a date range
     * @param startDate Start date (yyyy-MM-dd)
     * @param endDate End date (yyyy-MM-dd)
     * @return Revenue amount for the period
     */
    public double getRevenueByDateRange(String startDate, String endDate) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = dbConnection.getConnection();
            pstmt = conn.prepareStatement(SUM_PAYMENTS_BY_DATE_RANGE);
            pstmt.setString(1, startDate);
            pstmt.setString(2, endDate);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Failed to calculate revenue by date range: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt);
        }

        return 0.0;
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Map ResultSet to Payment object
     * @param rs ResultSet from query
     * @return Payment object
     * @throws SQLException if mapping fails
     */
    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setId(rs.getInt("id"));
        payment.setMemberId(rs.getInt("member_id"));
        payment.setAmount(rs.getDouble("amount"));

        String paymentDateStr = rs.getString("payment_date");
        if (paymentDateStr != null) {
            payment.setPaymentDate(LocalDateTime.parse(paymentDateStr.replace(" ", "T")));
        }

        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setTransactionId(rs.getString("transaction_id"));
        payment.setDescription(rs.getString("description"));
        payment.setReceiptNumber(rs.getString("receipt_number"));
        payment.setStatus(rs.getString("status"));

        int processedBy = rs.getInt("processed_by");
        if (!rs.wasNull()) {
            payment.setProcessedBy(processedBy);
        }

        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null) {
            payment.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
        }

        // Map joined data
        try {
            payment.setMemberName(rs.getString("member_name"));
            payment.setProcessedByName(rs.getString("processed_by_name"));
        } catch (SQLException e) {
            // These columns might not exist in all queries
        }

        return payment;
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
