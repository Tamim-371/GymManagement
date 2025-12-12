/**
 * FileExporter.java
 * Utility class for exporting data to files (File I/O requirement)
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.util;

import gym.model.*;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * FileExporter - Handles exporting data to CSV and TXT files
 * Demonstrates File I/O operations as required by the assignment
 */
public class FileExporter {

    // =========================================================================
    // CONSTANTS
    // =========================================================================

    private static final String EXPORT_FOLDER = "exports";
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final String CSV_SEPARATOR = ",";

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Private constructor - utility class
     */
    private FileExporter() {
        // Utility class - prevent instantiation
    }

    // =========================================================================
    // DIRECTORY MANAGEMENT
    // =========================================================================

    /**
     * Ensure export directory exists
     */
    private static void ensureExportDirectory() {
        File exportDir = new File(EXPORT_FOLDER);
        if (!exportDir.exists()) {
            exportDir.mkdirs();
            LoggerUtil.info("Export directory created: " + EXPORT_FOLDER);
        }
    }

    /**
     * Generate export file path with timestamp
     * @param prefix File name prefix
     * @param extension File extension (csv, txt)
     * @return Full file path
     */
    private static String generateFilePath(String prefix, String extension) {
        ensureExportDirectory();
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        return EXPORT_FOLDER + "/" + prefix + "_" + timestamp + "." + extension;
    }

    // =========================================================================
    // MEMBER EXPORT
    // =========================================================================

    /**
     * Export members list to CSV file
     * @param members List of members to export
     * @return File path of created file, or null if failed
     */
    public static String exportMembersToCSV(List<Member> members) {
        String filePath = generateFilePath("members_export", "csv");

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Write CSV header
            writer.println("ID,First Name,Last Name,Email,Phone,Gender," +
                    "Date of Birth,Join Date,Expiry Date,Status,Membership Plan,Trainer");

            // Write member data
            for (Member member : members) {
                writer.println(String.format("%d,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                        member.getId(),
                        escapeCSV(member.getFirstName()),
                        escapeCSV(member.getLastName()),
                        escapeCSV(member.getEmail()),
                        escapeCSV(member.getPhone()),
                        escapeCSV(member.getGender()),
                        member.getDateOfBirth() != null ? member.getDateOfBirth().toString() : "",
                        member.getJoinDate() != null ? member.getJoinDate().toString() : "",
                        member.getExpiryDate() != null ? member.getExpiryDate().toString() : "",
                        escapeCSV(member.getStatus()),
                        escapeCSV(member.getMembershipPlanName()),
                        escapeCSV(member.getTrainerName())
                ));
            }

            LoggerUtil.info("Members exported to CSV: " + filePath + " (" + members.size() + " records)");
            return filePath;

        } catch (IOException e) {
            LoggerUtil.error("Failed to export members to CSV: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export members list to TXT file
     * @param members List of members to export
     * @return File path of created file, or null if failed
     */
    public static String exportMembersToTXT(List<Member> members) {
        String filePath = generateFilePath("members_report", "txt");

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Write report header
            writer.println("=".repeat(80));
            writer.println("                    GYM MANAGEMENT SYSTEM - MEMBERS REPORT");
            writer.println("=".repeat(80));
            writer.println("Generated: " + LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.println("Total Members: " + members.size());
            writer.println("=".repeat(80));
            writer.println();

            // Write member details
            for (Member member : members) {
                writer.println("-".repeat(60));
                writer.println("Member ID: " + member.getId());
                writer.println("Name: " + member.getFullName());
                writer.println("Email: " + (member.getEmail() != null ? member.getEmail() : "N/A"));
                writer.println("Phone: " + (member.getPhone() != null ? member.getPhone() : "N/A"));
                writer.println("Gender: " + (member.getGender() != null ? member.getGender() : "N/A"));
                writer.println("Date of Birth: " + (member.getDateOfBirth() != null ?
                        member.getDateOfBirth().toString() : "N/A"));
                writer.println("Join Date: " + (member.getJoinDate() != null ?
                        member.getJoinDate().toString() : "N/A"));
                writer.println("Expiry Date: " + (member.getExpiryDate() != null ?
                        member.getExpiryDate().toString() : "N/A"));
                writer.println("Status: " + member.getStatus());
                writer.println("Membership Plan: " + (member.getMembershipPlanName() != null ?
                        member.getMembershipPlanName() : "N/A"));
                writer.println("Trainer: " + (member.getTrainerName() != null ?
                        member.getTrainerName() : "Not Assigned"));
                writer.println();
            }

            writer.println("=".repeat(80));
            writer.println("                           END OF REPORT");
            writer.println("=".repeat(80));

            LoggerUtil.info("Members exported to TXT: " + filePath + " (" + members.size() + " records)");
            return filePath;

        } catch (IOException e) {
            LoggerUtil.error("Failed to export members to TXT: " + e.getMessage());
            return null;
        }
    }

    // =========================================================================
    // PAYMENT EXPORT
    // =========================================================================

    /**
     * Export payments to CSV file
     * @param payments List of payments to export
     * @return File path of created file, or null if failed
     */
    public static String exportPaymentsToCSV(List<Payment> payments) {
        String filePath = generateFilePath("payments_export", "csv");

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Write CSV header
            writer.println("ID,Member Name,Amount,Payment Date,Payment Method," +
                    "Receipt Number,Description,Status");

            // Write payment data
            for (Payment payment : payments) {
                writer.println(String.format("%d,%s,%.2f,%s,%s,%s,%s,%s",
                        payment.getId(),
                        escapeCSV(payment.getMemberName()),
                        payment.getAmount(),
                        payment.getFormattedPaymentDate(),
                        escapeCSV(payment.getPaymentMethodDisplay()),
                        escapeCSV(payment.getReceiptNumber()),
                        escapeCSV(payment.getDescription()),
                        escapeCSV(payment.getStatus())
                ));
            }

            LoggerUtil.info("Payments exported to CSV: " + filePath + " (" + payments.size() + " records)");
            return filePath;

        } catch (IOException e) {
            LoggerUtil.error("Failed to export payments to CSV: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export payment report to TXT file
     * @param payments List of payments
     * @return File path of created file, or null if failed
     */
    public static String exportPaymentReportToTXT(List<Payment> payments) {
        String filePath = generateFilePath("payment_report", "txt");

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Calculate totals
            double totalAmount = payments.stream().mapToDouble(Payment::getAmount).sum();
            long completedCount = payments.stream().filter(Payment::isCompleted).count();

            // Write report header
            writer.println("=".repeat(80));
            writer.println("                    GYM MANAGEMENT SYSTEM - PAYMENT REPORT");
            writer.println("=".repeat(80));
            writer.println("Generated: " + LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.println();
            writer.println("SUMMARY");
            writer.println("-".repeat(40));
            writer.println(String.format("Total Transactions: %d", payments.size()));
            writer.println(String.format("Completed Transactions: %d", completedCount));
            writer.println(String.format("Total Revenue: $%.2f", totalAmount));
            writer.println("=".repeat(80));
            writer.println();

            // Write payment details
            writer.println("TRANSACTION DETAILS");
            writer.println("-".repeat(80));
            writer.println(String.format("%-8s %-25s %-12s %-15s %-10s",
                    "ID", "Member", "Amount", "Date", "Status"));
            writer.println("-".repeat(80));

            for (Payment payment : payments) {
                writer.println(String.format("%-8d %-25s $%-11.2f %-15s %-10s",
                        payment.getId(),
                        truncate(payment.getMemberName(), 24),
                        payment.getAmount(),
                        payment.getFormattedPaymentDate().substring(0, 10),
                        payment.getStatus()
                ));
            }

            writer.println("=".repeat(80));
            writer.println("                           END OF REPORT");
            writer.println("=".repeat(80));

            LoggerUtil.info("Payment report exported to TXT: " + filePath);
            return filePath;

        } catch (IOException e) {
            LoggerUtil.error("Failed to export payment report: " + e.getMessage());
            return null;
        }
    }

    // =========================================================================
    // TRAINER EXPORT
    // =========================================================================

    /**
     * Export trainers to CSV file
     * @param trainers List of trainers to export
     * @return File path of created file, or null if failed
     */
    public static String exportTrainersToCSV(List<Trainer> trainers) {
        String filePath = generateFilePath("trainers_export", "csv");

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Write CSV header
            writer.println("ID,First Name,Last Name,Email,Phone,Gender," +
                    "Specialization,Certification,Hire Date,Salary,Status");

            // Write trainer data
            for (Trainer trainer : trainers) {
                writer.println(String.format("%d,%s,%s,%s,%s,%s,%s,%s,%s,%.2f,%s",
                        trainer.getId(),
                        escapeCSV(trainer.getFirstName()),
                        escapeCSV(trainer.getLastName()),
                        escapeCSV(trainer.getEmail()),
                        escapeCSV(trainer.getPhone()),
                        escapeCSV(trainer.getGender()),
                        escapeCSV(trainer.getSpecialization()),
                        escapeCSV(trainer.getCertification()),
                        trainer.getHireDate() != null ? trainer.getHireDate().toString() : "",
                        trainer.getSalary(),
                        escapeCSV(trainer.getStatus())
                ));
            }

            LoggerUtil.info("Trainers exported to CSV: " + filePath + " (" + trainers.size() + " records)");
            return filePath;

        } catch (IOException e) {
            LoggerUtil.error("Failed to export trainers to CSV: " + e.getMessage());
            return null;
        }
    }

    // =========================================================================
    // MEMBERSHIP PLAN EXPORT
    // =========================================================================

    /**
     * Export membership plans to CSV file
     * @param plans List of plans to export
     * @return File path of created file, or null if failed
     */
    public static String exportPlansToCSV(List<MembershipPlan> plans) {
        String filePath = generateFilePath("membership_plans_export", "csv");

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Write CSV header
            writer.println("ID,Name,Description,Duration (Months),Price," +
                    "Features,Freeze Days,Guest Passes,Status");

            // Write plan data
            for (MembershipPlan plan : plans) {
                writer.println(String.format("%d,%s,%s,%d,%.2f,%s,%d,%d,%s",
                        plan.getId(),
                        escapeCSV(plan.getName()),
                        escapeCSV(plan.getDescription()),
                        plan.getDurationMonths(),
                        plan.getPrice(),
                        escapeCSV(plan.getFeatures()),
                        plan.getMaxFreezeDays(),
                        plan.getGuestPasses(),
                        escapeCSV(plan.getStatus())
                ));
            }

            LoggerUtil.info("Plans exported to CSV: " + filePath + " (" + plans.size() + " records)");
            return filePath;

        } catch (IOException e) {
            LoggerUtil.error("Failed to export plans to CSV: " + e.getMessage());
            return null;
        }
    }

    // =========================================================================
    // CHECK-IN EXPORT
    // =========================================================================

    /**
     * Export check-ins to CSV file
     * @param checkIns List of check-ins to export
     * @return File path of created file, or null if failed
     */
    public static String exportCheckInsToCSV(List<CheckIn> checkIns) {
        String filePath = generateFilePath("checkins_export", "csv");

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Write CSV header
            writer.println("ID,Member Name,Check In Time,Check Out Time,Duration (min)");

            // Write check-in data
            for (CheckIn checkIn : checkIns) {
                writer.println(String.format("%d,%s,%s,%s,%s",
                        checkIn.getId(),
                        escapeCSV(checkIn.getMemberName()),
                        checkIn.getFormattedCheckInTime(),
                        checkIn.getFormattedCheckOutTime(),
                        checkIn.getDurationMinutes() != null ?
                                checkIn.getDurationMinutes().toString() : ""
                ));
            }

            LoggerUtil.info("Check-ins exported to CSV: " + filePath + " (" + checkIns.size() + " records)");
            return filePath;

        } catch (IOException e) {
            LoggerUtil.error("Failed to export check-ins to CSV: " + e.getMessage());
            return null;
        }
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Escape string for CSV format
     * @param value String to escape
     * @return Escaped string
     */
    private static String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        // If contains comma, quote, or newline, wrap in quotes and escape quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Truncate string to specified length
     * @param value String to truncate
     * @param maxLength Maximum length
     * @return Truncated string
     */
    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }

    /**
     * Get export directory path
     * @return Export directory path
     */
    public static String getExportDirectory() {
        return EXPORT_FOLDER;
    }

    /**
     * Open export directory in file explorer
     * @return true if successful
     */
    public static boolean openExportDirectory() {
        try {
            ensureExportDirectory();
            File exportDir = new File(EXPORT_FOLDER);
            java.awt.Desktop.getDesktop().open(exportDir);
            return true;
        } catch (IOException e) {
            LoggerUtil.error("Failed to open export directory: " + e.getMessage());
            return false;
        }
    }
}
