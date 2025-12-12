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


public class PaymentService {


    private PaymentDAO paymentDAO;

    private ArrayList<Payment> paymentCache;
    private boolean cacheValid;

    private LinkedList<Payment> recentPaymentsQueue;
    private static final int MAX_RECENT_PAYMENTS = 20;

    private HashMap<String, Double> revenueCache;


    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
        this.paymentCache = new ArrayList<>();
        this.recentPaymentsQueue = new LinkedList<>();
        this.revenueCache = new HashMap<>();
        this.cacheValid = false;
    }


    public int createPayment(Payment payment) {
        try {
            String validationError = validatePayment(payment);
            if (validationError != null) {
                LoggerUtil.warning("Payment validation failed: " + validationError);
                return -1;
            }

            payment.generateReceiptNumber();

            int id = paymentDAO.insert(payment);

            if (id > 0) {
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


    public Payment getPaymentById(int id) {
        try {
            return paymentDAO.findById(id);
        } catch (Exception e) {
            LoggerUtil.error("Error getting payment by ID: " + e.getMessage());
            return null;
        }
    }


    public List<Payment> getPaymentsByMember(int memberId) {
        try {
            return paymentDAO.findByMemberId(memberId);
        } catch (Exception e) {
            LoggerUtil.error("Error getting payments by member: " + e.getMessage());
            return new ArrayList<>();
        }
    }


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


    private void addToRecentPayments(Payment payment) {
        recentPaymentsQueue.addFirst(payment);
        while (recentPaymentsQueue.size() > MAX_RECENT_PAYMENTS) {
            recentPaymentsQueue.removeLast();
        }
    }


    public List<Payment> getRecentPaymentsFromQueue() {
        return new ArrayList<>(recentPaymentsQueue);
    }


    public List<Payment> getRecentPayments(int limit) {
        try {
            return paymentDAO.findRecent(limit);
        } catch (Exception e) {
            LoggerUtil.error("Error getting recent payments: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    public List<Payment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        try {
            return paymentDAO.findByDateRange(startDate.toString(), endDate.toString());
        } catch (Exception e) {
            LoggerUtil.error("Error getting payments by date range: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    public List<Payment> getTodaysPayments() {
        LocalDate today = LocalDate.now();
        return getPaymentsByDateRange(today, today);
    }


    public List<Payment> getThisMonthsPayments() {
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate today = LocalDate.now();
        return getPaymentsByDateRange(startOfMonth, today);
    }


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


    public double getTodaysRevenue() {
        LocalDate today = LocalDate.now();
        return getRevenueByDateRange(today, today);
    }


    public double getThisMonthsRevenue() {
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate today = LocalDate.now();
        return getRevenueByDateRange(startOfMonth, today);
    }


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


    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalPayments", paymentDAO.count());
        stats.put("totalRevenue", getTotalRevenue());
        stats.put("todaysRevenue", getTodaysRevenue());
        stats.put("monthlyRevenue", getThisMonthsRevenue());

        return stats;
    }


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


    public void invalidateCache() {
        paymentCache.clear();
        revenueCache.clear();
        cacheValid = false;
    }


    public void refreshCache() {
        invalidateCache();
        getAllPayments();
    }


    public int getTotalCount() {
        return paymentDAO.count();
    }
}
