/**
 * PaymentService.java
 * Service class for payment business logic
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.service;

import gym.dao.PaymentDAO;
import gym.model.Payment;
import gym.util.LoggerUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * PaymentService - Handles payment business logic
 * Uses ArrayList, HashMap, and LinkedList (Collections Framework)
 */
public class PaymentService {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    private PaymentDAO paymentDAO;

    // Cache using ArrayList
    private ArrayList<Payment> paymentCache;
    private boolean cacheValid;

    // Recent payments queue using LinkedList
    private LinkedList<Payment> recentPaymentsQueue;
    private static final int MAX_RECENT_PAYMENTS = 20;

    // Revenue statistics cache using HashMap
    private HashMap<String, Double> revenueCache;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - initializes DAO and collections
     */
    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
        this.paymentCache = new ArrayList<>();
        this.recentPaymentsQueue = new LinkedList<>();
        this.revenueCache = new HashMap<>();
        this.cacheValid = false;
    }

    // =========================================================================
    // CRUD OPERATIONS
    // =========================================================================

    /**
     * Create a new payment
     * @param payment Payment object to create
     * @return Generated payment ID, or -1 if failed
     */
    public int createPayment(Payment payment) {
        try {
            String validationError = validatePayment(payment);
            if (validationError != null) {
                LoggerUtil.warning("Payment validation failed: " + validationError);
                return -1;
            }

            // Generate receipt number
            payment.generateReceiptNumber();

            int id = paymentDAO.insert(payment);

            if (id > 0) {
                // Add to recent payments queue
                addToRecentPayments(payment);
                invalidateCache();
                LoggerUtil.info("Payment created: " + payment.getFormattedAmount() +
                        " for member " + payment.getMemberId());
            }

            return id;

        } catch (Exception e) {
            LoggerUtil.error("Error creating payment: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Get all payments
     * @return List of all payments
     */
    public List<Payment> getAllPayments() {
        try {
            if (cacheValid && !paymentCache.isEmpty()) {
                return new ArrayList<>(paymentCache);
            }

            List<Payment> payments = paymentDAO.findAll();
            paymentCache.clear();
            paymentCache.addAll(payments);
            cacheValid = true;

            return payments;

        } catch (Exception e) {
            LoggerUtil.error("Error getting all payments: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get payment by ID
     * @param id Payment ID
     * @return Payment object or null
     */
    public Payment getPaymentById(int id) {
        try {
            return paymentDAO.findById(id);
        } catch (Exception e) {
            LoggerUtil.error("Error getting payment by ID: " + e.getMessage());
            return null;
        }
    }

    /**
     * Get payments for a member
     * @param memberId Member ID
     * @return List of payments for the member
     */
    public List<Payment> getPaymentsByMember(int memberId) {
        try {
            return paymentDAO.findByMemberId(memberId);
        } catch (Exception e) {
            LoggerUtil.error("Error getting payments by member: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Update a payment
     * @param payment Payment object with updated data
     * @return true if update successful
     */
    public boolean updatePayment(Payment payment) {
        try {
            String validationError = validatePayment(payment);
            if (validationError != null) {
                LoggerUtil.warning("Payment validation failed: " + validationError);
                return false;
            }

            boolean success = paymentDAO.update(payment);

            if (success) {
                invalidateCache();
                LoggerUtil.info("Payment updated: ID " + payment.getId());
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error updating payment: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete a payment
     * @param id Payment ID to delete
     * @return true if deletion successful
     */
    public boolean deletePayment(int id) {
        try {
            boolean success = paymentDAO.delete(id);

            if (success) {
                invalidateCache();
                LoggerUtil.info("Payment deleted: ID " + id);
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error deleting payment: " + e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // RECENT PAYMENTS (Using LinkedList)
    // =========================================================================

    /**
     * Add payment to recent payments queue
     * @param payment Payment to add
     */
    private void addToRecentPayments(Payment payment) {
        recentPaymentsQueue.addFirst(payment);
        while (recentPaymentsQueue.size() > MAX_RECENT_PAYMENTS) {
            recentPaymentsQueue.removeLast();
        }
    }

    /**
     * Get recent payments from queue
     * @return List of recent payments
     */
    public List<Payment> getRecentPaymentsFromQueue() {
        return new ArrayList<>(recentPaymentsQueue);
    }

    /**
     * Get recent payments from database
     * @param limit Number of payments to retrieve
     * @return List of recent payments
     */
    public List<Payment> getRecentPayments(int limit) {
        try {
            return paymentDAO.findRecent(limit);
        } catch (Exception e) {
            LoggerUtil.error("Error getting recent payments: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // =========================================================================
    // DATE RANGE QUERIES
    // =========================================================================

    /**
     * Get payments within a date range
     * @param startDate Start date
     * @param endDate End date
     * @return List of payments in the range
     */
    public List<Payment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        try {
            return paymentDAO.findByDateRange(startDate.toString(), endDate.toString());
        } catch (Exception e) {
            LoggerUtil.error("Error getting payments by date range: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get today's payments
     * @return List of today's payments
     */
    public List<Payment> getTodaysPayments() {
        LocalDate today = LocalDate.now();
        return getPaymentsByDateRange(today, today);
    }

    /**
     * Get this month's payments
     * @return List of this month's payments
     */
    public List<Payment> getThisMonthsPayments() {
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate today = LocalDate.now();
        return getPaymentsByDateRange(startOfMonth, today);
    }

    // =========================================================================
    // REVENUE STATISTICS (Using HashMap for caching)
    // =========================================================================

    /**
     * Get total revenue
     * @return Total revenue amount
     */
    public double getTotalRevenue() {
        try {
            String cacheKey = "total";
            if (revenueCache.containsKey(cacheKey)) {
                return revenueCache.get(cacheKey);
            }

            double total = paymentDAO.getTotalRevenue();
            revenueCache.put(cacheKey, total);
            return total;

        } catch (Exception e) {
            LoggerUtil.error("Error getting total revenue: " + e.getMessage());
            return 0.0;
        }
    }

    /**
     * Get revenue for a date range
     * @param startDate Start date
     * @param endDate End date
     * @return Revenue for the period
     */
    public double getRevenueByDateRange(LocalDate startDate, LocalDate endDate) {
        try {
            String cacheKey = startDate.toString() + "_" + endDate.toString();
            if (revenueCache.containsKey(cacheKey)) {
                return revenueCache.get(cacheKey);
            }

            double revenue = paymentDAO.getRevenueByDateRange(startDate.toString(), endDate.toString());
            revenueCache.put(cacheKey, revenue);
            return revenue;

        } catch (Exception e) {
            LoggerUtil.error("Error getting revenue by date range: " + e.getMessage());
            return 0.0;
        }
    }

    /**
     * Get today's revenue
     * @return Today's revenue
     */
    public double getTodaysRevenue() {
        LocalDate today = LocalDate.now();
        return getRevenueByDateRange(today, today);
    }

    /**
     * Get this month's revenue
     * @return This month's revenue
     */
    public double getThisMonthsRevenue() {
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate today = LocalDate.now();
        return getRevenueByDateRange(startOfMonth, today);
    }

    /**
     * Get revenue breakdown by payment method
     * @return Map of payment method to revenue
     */
    public Map<String, Double> getRevenueByPaymentMethod() {
        Map<String, Double> breakdown = new HashMap<>();

        for (Payment payment : getAllPayments()) {
            if (payment.isCompleted()) {
                String method = payment.getPaymentMethod();
                breakdown.merge(method, payment.getAmount(), Double::sum);
            }
        }

        return breakdown;
    }

    /**
     * Get payment statistics
     * @return Map of statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalPayments", paymentDAO.count());
        stats.put("totalRevenue", getTotalRevenue());
        stats.put("todaysRevenue", getTodaysRevenue());
        stats.put("monthlyRevenue", getThisMonthsRevenue());

        return stats;
    }

    // =========================================================================
    // VALIDATION
    // =========================================================================

    /**
     * Validate payment data
     * @param payment Payment to validate
     * @return Error message or null if valid
     */
    private String validatePayment(Payment payment) {
        if (payment == null) {
            return "Payment cannot be null";
        }

        if (payment.getMemberId() <= 0) {
            return "Member is required";
        }

        if (payment.getAmount() <= 0) {
            return "Amount must be positive";
        }

        return null;
    }

    // =========================================================================
    // CACHE MANAGEMENT
    // =========================================================================

    /**
     * Invalidate cache
     */
    public void invalidateCache() {
        paymentCache.clear();
        revenueCache.clear();
        cacheValid = false;
    }

    /**
     * Refresh cache
     */
    public void refreshCache() {
        invalidateCache();
        getAllPayments();
    }

    /**
     * Get total count
     * @return Total number of payments
     */
    public int getTotalCount() {
        return paymentDAO.count();
    }
}
