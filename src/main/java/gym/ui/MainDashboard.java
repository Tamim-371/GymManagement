/**
 * MainDashboard.java
 * Main dashboard window for the Gym Management System
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.ui;

import gym.model.Member;
import gym.model.User;
import gym.service.*;
import gym.threads.AutoRefreshThread;
import gym.threads.MembershipExpiryChecker;
import gym.ui.panels.*;
import gym.util.LoggerUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * MainDashboard - Main application window with tabbed interface
 * Demonstrates Swing GUI with JTabbedPane, Event Handling, and Multithreading
 */
public class MainDashboard extends JFrame {

    // =========================================================================
    // GUI COMPONENTS
    // =========================================================================

    private JTabbedPane tabbedPane;
    private JPanel statusPanel;
    private JLabel userLabel;
    private JLabel dateTimeLabel;
    private JLabel statsLabel;
    private JButton refreshButton;
    private JButton logoutButton;

    // Dashboard cards
    private JLabel totalMembersCard;
    private JLabel activeMembersCard;
    private JLabel todaysRevenueCard;
    private JLabel inGymCard;

    // Panels
    private MembersPanel membersPanel;
    private MembershipPlansPanel plansPanel;
    private TrainersPanel trainersPanel;
    private PaymentsPanel paymentsPanel;
    private CheckInPanel checkInPanel;
    private ReportsPanel reportsPanel;
    private SettingsPanel settingsPanel;

    // =========================================================================
    // SERVICES
    // =========================================================================

    private AuthService authService;
    private ReportService reportService;

    // =========================================================================
    // USER AND THREADS
    // =========================================================================

    private User currentUser;
    private AutoRefreshThread autoRefreshThread;
    private MembershipExpiryChecker expiryChecker;
    private Timer dateTimeTimer;

    // =========================================================================
    // CONSTANTS
    // =========================================================================

    private static final int FRAME_WIDTH = 1200;
    private static final int FRAME_HEIGHT = 750;
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_COLOR = new Color(44, 62, 80);

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - creates the main dashboard
     * @param user Logged in user
     */
    public MainDashboard(User user) {
        this.currentUser = user;
        this.authService = new AuthService();
        this.reportService = new ReportService();

        initializeFrame();
        createComponents();
        layoutComponents();
        addEventListeners();
        startBackgroundThreads();
        loadDashboardData();

        LoggerUtil.info("MainDashboard initialized for user: " + user.getUsername());
    }

    // =========================================================================
    // FRAME INITIALIZATION
    // =========================================================================

    /**
     * Initialize frame properties
     */
    private void initializeFrame() {
        setTitle("Gym Management System - Dashboard");
        setSize(FRAME_WIDTH, FRAME_HEIGHT);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 600));

        // Handle window closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleLogout();
            }
        });
    }

    // =========================================================================
    // COMPONENT CREATION
    // =========================================================================

    /**
     * Create all GUI components
     */
    private void createComponents() {
        // Create tabbed pane
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Create panels
        membersPanel = new MembersPanel();
        plansPanel = new MembershipPlansPanel();
        trainersPanel = new TrainersPanel();
        paymentsPanel = new PaymentsPanel();
        checkInPanel = new CheckInPanel();
        reportsPanel = new ReportsPanel();
        settingsPanel = new SettingsPanel();

        // User label
        userLabel = new JLabel("Welcome, " + currentUser.getFullName() +
                " (" + currentUser.getRole().toUpperCase() + ")");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        userLabel.setForeground(TEXT_COLOR);

        // DateTime label
        dateTimeLabel = new JLabel();
        dateTimeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateTimeLabel.setForeground(TEXT_COLOR);
        updateDateTime();

        // Stats label
        statsLabel = new JLabel("Loading...");
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statsLabel.setForeground(new Color(127, 140, 141));

        // Refresh button
        refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        refreshButton.setFocusPainted(false);

        // Logout button
        logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        logoutButton.setFocusPainted(false);
        logoutButton.setBackground(new Color(231, 76, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBorderPainted(false);

        // Dashboard stat cards
        totalMembersCard = createStatCard("Total Members", "0");
        activeMembersCard = createStatCard("Active Members", "0");
        todaysRevenueCard = createStatCard("Today's Revenue", "$0.00");
        inGymCard = createStatCard("Currently In Gym", "0");
    }

    /**
     * Create a statistic card label
     */
    private JLabel createStatCard(String title, String value) {
        JLabel card = new JLabel("<html><center><b style='font-size:10px;color:#7f8c8d;'>" +
                title + "</b><br><span style='font-size:18px;color:#2c3e50;'>" +
                value + "</span></center></html>");
        card.setHorizontalAlignment(SwingConstants.CENTER);
        card.setOpaque(true);
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                new EmptyBorder(15, 25, 15, 25)
        ));
        return card;
    }

    // =========================================================================
    // LAYOUT
    // =========================================================================

    /**
     * Layout all components
     */
    private void layoutComponents() {
        setLayout(new BorderLayout());

        // Header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Dashboard overview panel
        JPanel overviewPanel = createOverviewPanel();

        // Add tabs
        tabbedPane.addTab("Dashboard", createDashboardTab(overviewPanel));
        tabbedPane.addTab("Members", membersPanel);
        tabbedPane.addTab("Plans", plansPanel);
        tabbedPane.addTab("Trainers", trainersPanel);
        tabbedPane.addTab("Payments", paymentsPanel);
        tabbedPane.addTab("Check-In", checkInPanel);
        tabbedPane.addTab("Reports", reportsPanel);
        tabbedPane.addTab("Settings", settingsPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        statusPanel = createStatusPanel();
        add(statusPanel, BorderLayout.SOUTH);
    }

    /**
     * Create header panel
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        // Title
        JLabel titleLabel = new JLabel("GYM MANAGEMENT SYSTEM");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        // Right side panel
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        JLabel userIconLabel = new JLabel(currentUser.getFullName());
        userIconLabel.setForeground(Color.WHITE);
        userIconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        refreshButton.setPreferredSize(new Dimension(80, 28));
        logoutButton.setPreferredSize(new Dimension(80, 28));

        rightPanel.add(userIconLabel);
        rightPanel.add(refreshButton);
        rightPanel.add(logoutButton);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        return headerPanel;
    }

    /**
     * Create overview panel with stat cards
     */
    private JPanel createOverviewPanel() {
        JPanel overviewPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        overviewPanel.setBackground(BACKGROUND_COLOR);
        overviewPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        overviewPanel.add(totalMembersCard);
        overviewPanel.add(activeMembersCard);
        overviewPanel.add(todaysRevenueCard);
        overviewPanel.add(inGymCard);

        return overviewPanel;
    }

    /**
     * Create dashboard tab content
     */
    private JPanel createDashboardTab(JPanel overviewPanel) {
        JPanel dashboardPanel = new JPanel(new BorderLayout());
        dashboardPanel.setBackground(BACKGROUND_COLOR);

        // Add overview at top
        dashboardPanel.add(overviewPanel, BorderLayout.NORTH);

        // Create content area
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        // Expiring memberships panel
        JPanel expiringPanel = createInfoPanel("Expiring Memberships (7 days)",
                "No memberships expiring soon");

        // Recent activity panel
        JPanel activityPanel = createInfoPanel("Recent Activity",
                "Loading recent activity...");

        contentPanel.add(expiringPanel);
        contentPanel.add(activityPanel);

        dashboardPanel.add(contentPanel, BorderLayout.CENTER);

        return dashboardPanel;
    }

    /**
     * Create info panel for dashboard
     */
    private JPanel createInfoPanel(String title, String placeholder) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JTextArea contentArea = new JTextArea(placeholder);
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBackground(CARD_COLOR);

        JScrollPane scrollPane = new JScrollPane(contentArea);
        scrollPane.setBorder(null);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Create status panel
     */
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(52, 73, 94));
        panel.setBorder(new EmptyBorder(5, 15, 5, 15));

        statsLabel.setForeground(Color.WHITE);
        dateTimeLabel.setForeground(Color.WHITE);

        panel.add(statsLabel, BorderLayout.WEST);
        panel.add(dateTimeLabel, BorderLayout.EAST);

        return panel;
    }

    // =========================================================================
    // EVENT LISTENERS
    // =========================================================================

    /**
     * Add event listeners
     */
    private void addEventListeners() {
        // Refresh button
        refreshButton.addActionListener(e -> refreshData());

        // Logout button
        logoutButton.addActionListener(e -> handleLogout());

        // Tab change listener
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            String tabName = tabbedPane.getTitleAt(selectedIndex);
            LoggerUtil.debug("Tab changed to: " + tabName);
        });
    }

    // =========================================================================
    // BACKGROUND THREADS
    // =========================================================================

    /**
     * Start background threads
     */
    private void startBackgroundThreads() {
        // Start auto-refresh thread
        autoRefreshThread = new AutoRefreshThread(30000); // 30 seconds
        autoRefreshThread.addRefreshListener(() -> {
            loadDashboardData();
            updateStats();
        });
        autoRefreshThread.startRefresh();

        // Start membership expiry checker
        expiryChecker = new MembershipExpiryChecker(60000); // 60 seconds
        expiryChecker.addExpiryListener(new MembershipExpiryChecker.ExpiryListener() {
            @Override
            public void onExpiringMembersFound(List<Member> members) {
                if (!members.isEmpty()) {
                    showExpiryNotification(members.size() + " membership(s) expiring soon!");
                }
            }

            @Override
            public void onExpiredMembersFound(List<Member> members) {
                // Handled silently
            }

            @Override
            public void onMembershipsUpdated(int count) {
                if (count > 0) {
                    refreshData();
                }
            }
        });
        expiryChecker.startChecking();

        // Start datetime timer
        dateTimeTimer = new Timer(1000, e -> updateDateTime());
        dateTimeTimer.start();
    }

    /**
     * Stop all background threads
     */
    private void stopBackgroundThreads() {
        if (autoRefreshThread != null) {
            autoRefreshThread.stopRefresh();
        }
        if (expiryChecker != null) {
            expiryChecker.stopChecking();
        }
        if (dateTimeTimer != null) {
            dateTimeTimer.stop();
        }
    }

    // =========================================================================
    // DATA LOADING
    // =========================================================================

    /**
     * Load dashboard data
     */
    private void loadDashboardData() {
        SwingWorker<Map<String, Object>, Void> worker = new SwingWorker<>() {
            @Override
            protected Map<String, Object> doInBackground() {
                return reportService.getDashboardStatistics();
            }

            @Override
            protected void done() {
                try {
                    Map<String, Object> stats = get();
                    updateDashboardCards(stats);
                } catch (Exception e) {
                    LoggerUtil.error("Error loading dashboard data: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    /**
     * Update dashboard cards with data
     */
    private void updateDashboardCards(Map<String, Object> stats) {
        int totalMembers = (int) stats.getOrDefault("totalMembers", 0);
        int activeMembers = (int) stats.getOrDefault("activeMembers", 0);
        double todaysRevenue = (double) stats.getOrDefault("todaysRevenue", 0.0);
        int inGym = (int) stats.getOrDefault("currentlyInGym", 0);

        updateStatCard(totalMembersCard, "Total Members", String.valueOf(totalMembers));
        updateStatCard(activeMembersCard, "Active Members", String.valueOf(activeMembers));
        updateStatCard(todaysRevenueCard, "Today's Revenue", String.format("$%.2f", todaysRevenue));
        updateStatCard(inGymCard, "Currently In Gym", String.valueOf(inGym));
    }

    /**
     * Update a stat card
     */
    private void updateStatCard(JLabel card, String title, String value) {
        card.setText("<html><center><b style='font-size:10px;color:#7f8c8d;'>" +
                title + "</b><br><span style='font-size:18px;color:#2c3e50;'>" +
                value + "</span></center></html>");
    }

    /**
     * Refresh all data
     */
    private void refreshData() {
        loadDashboardData();
        membersPanel.refreshData();
        plansPanel.refreshData();
        trainersPanel.refreshData();
        paymentsPanel.refreshData();
        checkInPanel.refreshData();
        updateStats();
        LoggerUtil.info("Dashboard data refreshed");
    }

    /**
     * Update status bar stats
     */
    private void updateStats() {
        statsLabel.setText("Auto-refresh active | Last refresh: " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    /**
     * Update date/time display
     */
    private void updateDateTime() {
        dateTimeLabel.setText(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy  HH:mm:ss")));
    }

    // =========================================================================
    // NOTIFICATIONS
    // =========================================================================

    /**
     * Show expiry notification
     */
    private void showExpiryNotification(String message) {
        // Show in status bar instead of popup to avoid annoying user
        statsLabel.setText(message);
        statsLabel.setForeground(new Color(241, 196, 15));

        // Reset after 5 seconds
        Timer resetTimer = new Timer(5000, e -> {
            updateStats();
            statsLabel.setForeground(Color.WHITE);
        });
        resetTimer.setRepeats(false);
        resetTimer.start();
    }

    // =========================================================================
    // LOGOUT
    // =========================================================================

    /**
     * Handle logout action
     */
    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            // Stop background threads
            stopBackgroundThreads();

            // Logout user
            authService.logout();
            LoggerUtil.logUserLogout(currentUser.getUsername());

            // Show login frame
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);

            // Close dashboard
            dispose();
        }
    }
}
