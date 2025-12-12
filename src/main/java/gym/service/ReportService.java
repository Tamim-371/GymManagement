/**
 * ReportService.java
 * Service class for generating reports and exports
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.service;

import gym.model.*;
import gym.util.FileExporter;
import gym.util.LoggerUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ReportService - Handles report generation and data export
 * Uses ArrayList and HashMap (Collections Framework)
 */
public class ReportService {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    private MemberService memberService;
    private MembershipPlanService planService;
    private TrainerService trainerService;
    private PaymentService paymentService;
    private CheckInService checkInService;

    // Report cache using HashMap
    private HashMap<String, Object> reportCache;

    // Export history using ArrayList
    private ArrayList<String> exportHistory;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - initializes services and collections
     */
    public ReportService() {
        this.memberService = new MemberService();
        this.planService = new MembershipPlanService();
        this.trainerService = new TrainerService();
        this.paymentService = new PaymentService();
        this.checkInService = new CheckInService();
        this.reportCache = new HashMap<>();
        this.exportHistory = new ArrayList<>();
    }

    // =========================================================================
    // DASHBOARD STATISTICS
    // =========================================================================

    /**
     * Get dashboard overview statistics
     * @return Map of dashboard statistics
     */
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> stats = new HashMap<>();

        try {
            // Member statistics
            stats.put("totalMembers", memberService.getTotalCount());
            stats.put("activeMembers", memberService.getActiveCount());
            stats.put("expiringMembers", memberService.getExpiringMembers().size());

            // Plan statistics
            stats.put("totalPlans", planService.getTotalCount());
            stats.put("activePlans", planService.getActiveCount());

            // Trainer statistics
            stats.put("totalTrainers", trainerService.getTotalCount());
            stats.put("activeTrainers", trainerService.getActiveCount());

            // Payment statistics
            stats.put("totalRevenue", paymentService.getTotalRevenue());
            stats.put("monthlyRevenue", paymentService.getThisMonthsRevenue());
            stats.put("todaysRevenue", paymentService.getTodaysRevenue());

            // Check-in statistics
            stats.put("currentlyInGym", checkInService.getCurrentGymCount());
            stats.put("todaysCheckIns", checkInService.getTodaysCheckInCount());

            // Cache the stats
            reportCache.put("dashboardStats", stats);

        } catch (Exception e) {
            LoggerUtil.error("Error getting dashboard statistics: " + e.getMessage());
        }

        return stats;
    }

    // =========================================================================
    // MEMBER REPORTS
    // =========================================================================

    /**
     * Get member overview report
     * @return Map containing member report data
     */
    public Map<String, Object> getMemberReport() {
        Map<String, Object> report = new HashMap<>();

        try {
            List<Member> allMembers = memberService.getAllMembers();
            List<Member> activeMembers = memberService.getActiveMembers();
            List<Member> expiringMembers = memberService.getExpiringMembers();
            List<Member> expiredMembers = memberService.getExpiredMembers();

            report.put("allMembers", allMembers);
            report.put("activeMembers", activeMembers);
            report.put("expiringMembers", expiringMembers);
            report.put("expiredMembers", expiredMembers);

            // Counts
            report.put("totalCount", allMembers.size());
            report.put("activeCount", activeMembers.size());
            report.put("expiringCount", expiringMembers.size());
            report.put("expiredCount", expiredMembers.size());

            // Gender distribution
            Map<String, Integer> genderDistribution = new HashMap<>();
            for (Member member : allMembers) {
                String gender = member.getGender() != null ? member.getGender() : "Unknown";
                genderDistribution.merge(gender, 1, Integer::sum);
            }
            report.put("genderDistribution", genderDistribution);

        } catch (Exception e) {
            LoggerUtil.error("Error generating member report: " + e.getMessage());
        }

        return report;
    }

    // =========================================================================
    // PAYMENT REPORTS
    // =========================================================================

    /**
     * Get payment summary report
     * @return Map containing payment report data
     */
    public Map<String, Object> getPaymentReport() {
        Map<String, Object> report = new HashMap<>();

        try {
            List<Payment> allPayments = paymentService.getAllPayments();
            List<Payment> todaysPayments = paymentService.getTodaysPayments();
            List<Payment> monthlyPayments = paymentService.getThisMonthsPayments();

            report.put("allPayments", allPayments);
            report.put("todaysPayments", todaysPayments);
            report.put("monthlyPayments", monthlyPayments);

            // Revenue figures
            report.put("totalRevenue", paymentService.getTotalRevenue());
            report.put("todaysRevenue", paymentService.getTodaysRevenue());
            report.put("monthlyRevenue", paymentService.getThisMonthsRevenue());

            // Payment method breakdown
            report.put("paymentMethodBreakdown", paymentService.getRevenueByPaymentMethod());

        } catch (Exception e) {
            LoggerUtil.error("Error generating payment report: " + e.getMessage());
        }

        return report;
    }

    // =========================================================================
    // EXPORT FUNCTIONALITY (File I/O)
    // =========================================================================

    /**
     * Export members to CSV
     * @return File path or null if failed
     */
    public String exportMembersToCSV() {
        try {
            List<Member> members = memberService.getAllMembers();
            String filePath = FileExporter.exportMembersToCSV(members);

            if (filePath != null) {
                exportHistory.add("Members CSV: " + filePath);
                LoggerUtil.info("Members exported to CSV: " + filePath);
            }

            return filePath;

        } catch (Exception e) {
            LoggerUtil.error("Error exporting members to CSV: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export members to TXT report
     * @return File path or null if failed
     */
    public String exportMembersToTXT() {
        try {
            List<Member> members = memberService.getAllMembers();
            String filePath = FileExporter.exportMembersToTXT(members);

            if (filePath != null) {
                exportHistory.add("Members TXT: " + filePath);
                LoggerUtil.info("Members exported to TXT: " + filePath);
            }

            return filePath;

        } catch (Exception e) {
            LoggerUtil.error("Error exporting members to TXT: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export payments to CSV
     * @return File path or null if failed
     */
    public String exportPaymentsToCSV() {
        try {
            List<Payment> payments = paymentService.getAllPayments();
            String filePath = FileExporter.exportPaymentsToCSV(payments);

            if (filePath != null) {
                exportHistory.add("Payments CSV: " + filePath);
                LoggerUtil.info("Payments exported to CSV: " + filePath);
            }

            return filePath;

        } catch (Exception e) {
            LoggerUtil.error("Error exporting payments to CSV: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export payment report to TXT
     * @return File path or null if failed
     */
    public String exportPaymentReportToTXT() {
        try {
            List<Payment> payments = paymentService.getAllPayments();
            String filePath = FileExporter.exportPaymentReportToTXT(payments);

            if (filePath != null) {
                exportHistory.add("Payment Report TXT: " + filePath);
                LoggerUtil.info("Payment report exported to TXT: " + filePath);
            }

            return filePath;

        } catch (Exception e) {
            LoggerUtil.error("Error exporting payment report: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export trainers to CSV
     * @return File path or null if failed
     */
    public String exportTrainersToCSV() {
        try {
            List<Trainer> trainers = trainerService.getAllTrainers();
            String filePath = FileExporter.exportTrainersToCSV(trainers);

            if (filePath != null) {
                exportHistory.add("Trainers CSV: " + filePath);
                LoggerUtil.info("Trainers exported to CSV: " + filePath);
            }

            return filePath;

        } catch (Exception e) {
            LoggerUtil.error("Error exporting trainers to CSV: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export membership plans to CSV
     * @return File path or null if failed
     */
    public String exportPlansToCSV() {
        try {
            List<MembershipPlan> plans = planService.getAllPlans();
            String filePath = FileExporter.exportPlansToCSV(plans);

            if (filePath != null) {
                exportHistory.add("Plans CSV: " + filePath);
                LoggerUtil.info("Plans exported to CSV: " + filePath);
            }

            return filePath;

        } catch (Exception e) {
            LoggerUtil.error("Error exporting plans to CSV: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export check-ins to CSV
     * @return File path or null if failed
     */
    public String exportCheckInsToCSV() {
        try {
            List<CheckIn> checkIns = checkInService.getTodaysCheckIns();
            String filePath = FileExporter.exportCheckInsToCSV(checkIns);

            if (filePath != null) {
                exportHistory.add("Check-ins CSV: " + filePath);
                LoggerUtil.info("Check-ins exported to CSV: " + filePath);
            }

            return filePath;

        } catch (Exception e) {
            LoggerUtil.error("Error exporting check-ins to CSV: " + e.getMessage());
            return null;
        }
    }

    // =========================================================================
    // EXPORT HISTORY (Using ArrayList)
    // =========================================================================

    /**
     * Get export history
     * @return List of export history entries
     */
    public List<String> getExportHistory() {
        return new ArrayList<>(exportHistory);
    }

    /**
     * Clear export history
     */
    public void clearExportHistory() {
        exportHistory.clear();
    }

    /**
     * Open export directory
     * @return true if successful
     */
    public boolean openExportDirectory() {
        return FileExporter.openExportDirectory();
    }

    // =========================================================================
    // CACHE MANAGEMENT
    // =========================================================================

    /**
     * Clear report cache
     */
    public void clearCache() {
        reportCache.clear();
    }

    /**
     * Get cached report
     * @param key Cache key
     * @return Cached report or null
     */
    public Object getCachedReport(String key) {
        return reportCache.get(key);
    }

    /**
     * Refresh all services
     */
    public void refreshAll() {
        memberService.refreshCache();
        planService.refreshCache();
        trainerService.refreshCache();
        paymentService.refreshCache();
        checkInService.refresh();
        clearCache();
    }
}
