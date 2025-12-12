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


public class ReportService {



    private MemberService memberService;
    private MembershipPlanService planService;
    private TrainerService trainerService;
    private PaymentService paymentService;
    private CheckInService checkInService;

    private HashMap<String, Object> reportCache;

    private ArrayList<String> exportHistory;


    public ReportService() {
        this.memberService = new MemberService();
        this.planService = new MembershipPlanService();
        this.trainerService = new TrainerService();
        this.paymentService = new PaymentService();
        this.checkInService = new CheckInService();
        this.reportCache = new HashMap<>();
        this.exportHistory = new ArrayList<>();
    }


    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> stats = new HashMap<>();

        try {
            stats.put("totalMembers", memberService.getTotalCount());
            stats.put("activeMembers", memberService.getActiveCount());
            stats.put("expiringMembers", memberService.getExpiringMembers().size());

            stats.put("totalPlans", planService.getTotalCount());
            stats.put("activePlans", planService.getActiveCount());

            stats.put("totalTrainers", trainerService.getTotalCount());
            stats.put("activeTrainers", trainerService.getActiveCount());


            stats.put("totalRevenue", paymentService.getTotalRevenue());
            stats.put("monthlyRevenue", paymentService.getThisMonthsRevenue());
            stats.put("todaysRevenue", paymentService.getTodaysRevenue());

            stats.put("currentlyInGym", checkInService.getCurrentGymCount());
            stats.put("todaysCheckIns", checkInService.getTodaysCheckInCount());

            reportCache.put("dashboardStats", stats);

        } catch (Exception e) {
            LoggerUtil.error("Error getting dashboard statistics: " + e.getMessage());
        }

        return stats;
    }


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

            report.put("totalCount", allMembers.size());
            report.put("activeCount", activeMembers.size());
            report.put("expiringCount", expiringMembers.size());
            report.put("expiredCount", expiredMembers.size());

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


    public Map<String, Object> getPaymentReport() {
        Map<String, Object> report = new HashMap<>();

        try {
            List<Payment> allPayments = paymentService.getAllPayments();
            List<Payment> todaysPayments = paymentService.getTodaysPayments();
            List<Payment> monthlyPayments = paymentService.getThisMonthsPayments();

            report.put("allPayments", allPayments);
            report.put("todaysPayments", todaysPayments);
            report.put("monthlyPayments", monthlyPayments);

            report.put("totalRevenue", paymentService.getTotalRevenue());
            report.put("todaysRevenue", paymentService.getTodaysRevenue());
            report.put("monthlyRevenue", paymentService.getThisMonthsRevenue());

            report.put("paymentMethodBreakdown", paymentService.getRevenueByPaymentMethod());

        } catch (Exception e) {
            LoggerUtil.error("Error generating payment report: " + e.getMessage());
        }

        return report;
    }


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


    public List<String> getExportHistory() {
        return new ArrayList<>(exportHistory);
    }


    public void clearExportHistory() {
        exportHistory.clear();
    }


    public boolean openExportDirectory() {
        return FileExporter.openExportDirectory();
    }


    public void clearCache() {
        reportCache.clear();
    }


    public Object getCachedReport(String key) {
        return reportCache.get(key);
    }


    public void refreshAll() {
        memberService.refreshCache();
        planService.refreshCache();
        trainerService.refreshCache();
        paymentService.refreshCache();
        checkInService.refresh();
        clearCache();
    }
}
