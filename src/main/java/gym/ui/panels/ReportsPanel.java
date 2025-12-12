/**
 * ReportsPanel.java
 * Panel for generating reports and exporting data (File I/O)
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.ui.panels;

import gym.service.ReportService;
import gym.util.LoggerUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.Map;

/**
 * ReportsPanel - Interface for reports and exports
 * Demonstrates File I/O operations
 */
public class ReportsPanel extends JPanel {

    private JTextArea reportOutput;
    private JLabel statusLabel;
    private JProgressBar exportProgress;

    // Export buttons
    private JButton exportMembersCSVButton;
    private JButton exportMembersTXTButton;
    private JButton exportPaymentsCSVButton;
    private JButton exportPaymentReportButton;
    private JButton exportTrainersCSVButton;
    private JButton exportPlansCSVButton;
    private JButton exportCheckInsButton;
    private JButton openExportFolderButton;

    // Report buttons
    private JButton memberReportButton;
    private JButton paymentReportButton;
    private JButton dashboardReportButton;
    private JButton clearButton;

    private ReportService reportService;

    public ReportsPanel() {
        reportService = new ReportService();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        createComponents();
        layoutComponents();
        addEventListeners();
    }

    private void createComponents() {
        reportOutput = new JTextArea();
        reportOutput.setEditable(false);
        reportOutput.setFont(new Font("Consolas", Font.PLAIN, 12));

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));

        exportProgress = new JProgressBar();
        exportProgress.setVisible(false);

        // Export buttons
        exportMembersCSVButton = new JButton("Members (CSV)");
        exportMembersTXTButton = new JButton("Members Report (TXT)");
        exportPaymentsCSVButton = new JButton("Payments (CSV)");
        exportPaymentReportButton = new JButton("Payment Report (TXT)");
        exportTrainersCSVButton = new JButton("Trainers (CSV)");
        exportPlansCSVButton = new JButton("Plans (CSV)");
        exportCheckInsButton = new JButton("Check-ins (CSV)");
        openExportFolderButton = new JButton("Open Export Folder");

        // Report buttons
        memberReportButton = new JButton("Member Statistics");
        paymentReportButton = new JButton("Payment Statistics");
        dashboardReportButton = new JButton("Dashboard Summary");
        clearButton = new JButton("Clear");
    }

    private void layoutComponents() {
        // Left panel - Export options
        JPanel exportPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        exportPanel.setBorder(new TitledBorder("Export Data (File I/O)"));

        exportPanel.add(new JLabel("Export to CSV:"));
        exportPanel.add(exportMembersCSVButton);
        exportPanel.add(exportPaymentsCSVButton);
        exportPanel.add(exportTrainersCSVButton);
        exportPanel.add(exportPlansCSVButton);
        exportPanel.add(exportCheckInsButton);

        exportPanel.add(Box.createVerticalStrut(10));
        exportPanel.add(new JLabel("Export Reports (TXT):"));
        exportPanel.add(exportMembersTXTButton);
        exportPanel.add(exportPaymentReportButton);

        exportPanel.add(Box.createVerticalStrut(10));
        exportPanel.add(openExportFolderButton);

        // Right panel - View reports
        JPanel viewPanel = new JPanel(new BorderLayout(5, 5));
        viewPanel.setBorder(new TitledBorder("View Reports"));

        JPanel reportButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        reportButtonsPanel.add(memberReportButton);
        reportButtonsPanel.add(paymentReportButton);
        reportButtonsPanel.add(dashboardReportButton);
        reportButtonsPanel.add(clearButton);

        JScrollPane outputScroll = new JScrollPane(reportOutput);
        outputScroll.setPreferredSize(new Dimension(600, 400));

        viewPanel.add(reportButtonsPanel, BorderLayout.NORTH);
        viewPanel.add(outputScroll, BorderLayout.CENTER);

        // Status panel
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(exportProgress, BorderLayout.CENTER);

        // Main split
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                exportPanel, viewPanel);
        splitPane.setDividerLocation(200);

        add(splitPane, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
    }

    private void addEventListeners() {
        exportMembersCSVButton.addActionListener(e -> exportMembersCSV());
        exportMembersTXTButton.addActionListener(e -> exportMembersTXT());
        exportPaymentsCSVButton.addActionListener(e -> exportPaymentsCSV());
        exportPaymentReportButton.addActionListener(e -> exportPaymentReport());
        exportTrainersCSVButton.addActionListener(e -> exportTrainersCSV());
        exportPlansCSVButton.addActionListener(e -> exportPlansCSV());
        exportCheckInsButton.addActionListener(e -> exportCheckInsCSV());
        openExportFolderButton.addActionListener(e -> openExportFolder());

        memberReportButton.addActionListener(e -> showMemberReport());
        paymentReportButton.addActionListener(e -> showPaymentReport());
        dashboardReportButton.addActionListener(e -> showDashboardReport());
        clearButton.addActionListener(e -> reportOutput.setText(""));
    }

    private void exportMembersCSV() {
        setStatus("Exporting members to CSV...");
        String filePath = reportService.exportMembersToCSV();
        showExportResult(filePath, "Members CSV");
    }

    private void exportMembersTXT() {
        setStatus("Exporting members report...");
        String filePath = reportService.exportMembersToTXT();
        showExportResult(filePath, "Members Report");
    }

    private void exportPaymentsCSV() {
        setStatus("Exporting payments to CSV...");
        String filePath = reportService.exportPaymentsToCSV();
        showExportResult(filePath, "Payments CSV");
    }

    private void exportPaymentReport() {
        setStatus("Exporting payment report...");
        String filePath = reportService.exportPaymentReportToTXT();
        showExportResult(filePath, "Payment Report");
    }

    private void exportTrainersCSV() {
        setStatus("Exporting trainers to CSV...");
        String filePath = reportService.exportTrainersToCSV();
        showExportResult(filePath, "Trainers CSV");
    }

    private void exportPlansCSV() {
        setStatus("Exporting plans to CSV...");
        String filePath = reportService.exportPlansToCSV();
        showExportResult(filePath, "Plans CSV");
    }

    private void exportCheckInsCSV() {
        setStatus("Exporting check-ins to CSV...");
        String filePath = reportService.exportCheckInsToCSV();
        showExportResult(filePath, "Check-ins CSV");
    }

    private void showExportResult(String filePath, String exportType) {
        if (filePath != null) {
            setStatus(exportType + " exported successfully: " + filePath);
            appendOutput("\n[EXPORT] " + exportType + " saved to: " + filePath + "\n");
            JOptionPane.showMessageDialog(this,
                    exportType + " exported successfully!\n\nFile: " + filePath,
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } else {
            setStatus("Export failed");
            JOptionPane.showMessageDialog(this,
                    "Failed to export " + exportType,
                    "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openExportFolder() {
        if (reportService.openExportDirectory()) {
            setStatus("Export folder opened");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Could not open export folder",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showMemberReport() {
        setStatus("Generating member report...");
        Map<String, Object> report = reportService.getMemberReport();

        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(60)).append("\n");
        sb.append("             MEMBER STATISTICS REPORT\n");
        sb.append("=".repeat(60)).append("\n\n");

        sb.append(String.format("Total Members: %d\n", report.get("totalCount")));
        sb.append(String.format("Active Members: %d\n", report.get("activeCount")));
        sb.append(String.format("Expiring Soon: %d\n", report.get("expiringCount")));
        sb.append(String.format("Expired: %d\n", report.get("expiredCount")));

        @SuppressWarnings("unchecked")
        Map<String, Integer> genderDist = (Map<String, Integer>) report.get("genderDistribution");
        if (genderDist != null && !genderDist.isEmpty()) {
            sb.append("\nGender Distribution:\n");
            for (Map.Entry<String, Integer> entry : genderDist.entrySet()) {
                sb.append(String.format("  %s: %d\n", entry.getKey(), entry.getValue()));
            }
        }

        sb.append("\n").append("=".repeat(60)).append("\n");

        reportOutput.setText(sb.toString());
        setStatus("Member report generated");
    }

    private void showPaymentReport() {
        setStatus("Generating payment report...");
        Map<String, Object> report = reportService.getPaymentReport();

        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(60)).append("\n");
        sb.append("             PAYMENT STATISTICS REPORT\n");
        sb.append("=".repeat(60)).append("\n\n");

        sb.append(String.format("Total Revenue: $%.2f\n", report.get("totalRevenue")));
        sb.append(String.format("Today's Revenue: $%.2f\n", report.get("todaysRevenue")));
        sb.append(String.format("Monthly Revenue: $%.2f\n", report.get("monthlyRevenue")));

        @SuppressWarnings("unchecked")
        Map<String, Double> methodBreakdown = (Map<String, Double>) report.get("paymentMethodBreakdown");
        if (methodBreakdown != null && !methodBreakdown.isEmpty()) {
            sb.append("\nRevenue by Payment Method:\n");
            for (Map.Entry<String, Double> entry : methodBreakdown.entrySet()) {
                sb.append(String.format("  %s: $%.2f\n", entry.getKey(), entry.getValue()));
            }
        }

        sb.append("\n").append("=".repeat(60)).append("\n");

        reportOutput.setText(sb.toString());
        setStatus("Payment report generated");
    }

    private void showDashboardReport() {
        setStatus("Generating dashboard report...");
        Map<String, Object> stats = reportService.getDashboardStatistics();

        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(60)).append("\n");
        sb.append("             DASHBOARD SUMMARY REPORT\n");
        sb.append("=".repeat(60)).append("\n\n");

        sb.append("MEMBERS\n");
        sb.append("-".repeat(30)).append("\n");
        sb.append(String.format("  Total Members: %d\n", stats.get("totalMembers")));
        sb.append(String.format("  Active Members: %d\n", stats.get("activeMembers")));
        sb.append(String.format("  Expiring Soon: %d\n", stats.get("expiringMembers")));

        sb.append("\nPLANS & TRAINERS\n");
        sb.append("-".repeat(30)).append("\n");
        sb.append(String.format("  Total Plans: %d\n", stats.get("totalPlans")));
        sb.append(String.format("  Active Plans: %d\n", stats.get("activePlans")));
        sb.append(String.format("  Total Trainers: %d\n", stats.get("totalTrainers")));
        sb.append(String.format("  Active Trainers: %d\n", stats.get("activeTrainers")));

        sb.append("\nREVENUE\n");
        sb.append("-".repeat(30)).append("\n");
        sb.append(String.format("  Total Revenue: $%.2f\n", stats.get("totalRevenue")));
        sb.append(String.format("  Monthly Revenue: $%.2f\n", stats.get("monthlyRevenue")));
        sb.append(String.format("  Today's Revenue: $%.2f\n", stats.get("todaysRevenue")));

        sb.append("\nGYM ACTIVITY\n");
        sb.append("-".repeat(30)).append("\n");
        sb.append(String.format("  Currently In Gym: %d\n", stats.get("currentlyInGym")));
        sb.append(String.format("  Today's Check-ins: %d\n", stats.get("todaysCheckIns")));

        sb.append("\n").append("=".repeat(60)).append("\n");

        reportOutput.setText(sb.toString());
        setStatus("Dashboard report generated");
    }

    private void setStatus(String status) {
        statusLabel.setText(status);
        LoggerUtil.debug("Reports: " + status);
    }

    private void appendOutput(String text) {
        reportOutput.append(text);
        reportOutput.setCaretPosition(reportOutput.getDocument().getLength());
    }

    public void refreshData() {
        // No specific data to refresh
    }
}
