/**
 * Main.java
 * Main application entry point for the Gym Management System
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym;

import gym.ui.LoginFrame;
import gym.util.ConfigManager;
import gym.util.DatabaseConnection;
import gym.util.LoggerUtil;

import javax.swing.*;
import java.awt.*;

/**
 * Main - Application entry point
 * Initializes the application and displays the login screen
 */
public class Main {

    /**
     * Main method - application entry point
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        // Log application start
        LoggerUtil.logApplicationStart();

        try {
            // Set system look and feel for better appearance
            setLookAndFeel();

            // Initialize configuration
            LoggerUtil.info("Loading configuration...");
            ConfigManager.getInstance();

            // Initialize database connection
            LoggerUtil.info("Initializing database...");
            initializeDatabase();

            // Launch application on Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                try {
                    // Show splash screen (optional)
                    showSplashScreen();

                    // Create and display login frame
                    LoginFrame loginFrame = new LoginFrame();
                    loginFrame.setVisible(true);

                    LoggerUtil.info("Application UI launched successfully");

                } catch (Exception e) {
                    LoggerUtil.error("Error launching application UI: " + e.getMessage(), e);
                    showErrorDialog("Failed to launch application: " + e.getMessage());
                    System.exit(1);
                }
            });

        } catch (Exception e) {
            LoggerUtil.error("Critical error during application startup: " + e.getMessage(), e);
            showErrorDialog("Critical error: " + e.getMessage());
            System.exit(1);
        }

        // Add shutdown hook for cleanup
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LoggerUtil.logApplicationShutdown();
            DatabaseConnection.getInstance().closeConnection();
        }));
    }

    /**
     * Set the look and feel for the application
     */
    private static void setLookAndFeel() {
        try {
            // Try to use system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Customize some UI defaults for better appearance
            UIManager.put("Button.focus", new Color(0, 0, 0, 0));
            UIManager.put("Table.showGrid", true);
            UIManager.put("Table.gridColor", new Color(220, 220, 220));

            LoggerUtil.info("Look and feel set to: " + UIManager.getSystemLookAndFeelClassName());

        } catch (Exception e) {
            LoggerUtil.warning("Could not set system look and feel: " + e.getMessage());
            // Continue with default look and feel
        }
    }

    /**
     * Initialize the database
     */
    private static void initializeDatabase() {
        try {
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();

            // Test connection
            if (!dbConnection.testConnection()) {
                throw new Exception("Database connection test failed");
            }

            // Check if tables exist, if not, initialize
            if (!dbConnection.tablesExist()) {
                LoggerUtil.info("Database tables not found. Initializing schema...");

                if (dbConnection.initializeDatabase()) {
                    LoggerUtil.info("Database schema initialized successfully");
                } else {
                    LoggerUtil.warning("Database initialization may have failed. " +
                            "Please check schema.sql file location.");
                }
            } else {
                LoggerUtil.info("Database tables verified");
            }

        } catch (Exception e) {
            LoggerUtil.error("Database initialization error: " + e.getMessage());
            throw new RuntimeException("Failed to initialize database: " + e.getMessage(), e);
        }
    }

    /**
     * Show a brief splash screen
     */
    private static void showSplashScreen() {
        // Create splash window
        JWindow splash = new JWindow();
        splash.setSize(400, 200);
        splash.setLocationRelativeTo(null);

        // Create splash content
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(41, 128, 185));
        content.setBorder(BorderFactory.createLineBorder(new Color(30, 100, 150), 2));

        // Title
        JLabel titleLabel = new JLabel("GYM MANAGEMENT SYSTEM", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 10, 0));

        // Loading text
        JLabel loadingLabel = new JLabel("Loading...", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        loadingLabel.setForeground(new Color(200, 200, 200));

        // Version
        JLabel versionLabel = new JLabel("Version 1.0.0", SwingConstants.CENTER);
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        versionLabel.setForeground(new Color(180, 180, 180));
        versionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Progress bar
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));

        content.add(titleLabel, BorderLayout.NORTH);
        content.add(loadingLabel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(progressBar, BorderLayout.CENTER);
        bottomPanel.add(versionLabel, BorderLayout.SOUTH);
        content.add(bottomPanel, BorderLayout.SOUTH);

        splash.setContentPane(content);
        splash.setVisible(true);

        // Keep splash visible for a short time
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            // Ignore
        }

        splash.dispose();
    }

    /**
     * Show error dialog for critical errors
     * @param message Error message
     */
    private static void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(
                null,
                "An error occurred during startup:\n\n" + message +
                        "\n\nPlease check:\n" +
                        "1. SQLite JDBC driver is in the classpath\n" +
                        "2. Database schema.sql file exists\n" +
                        "3. Application has write permissions\n\n" +
                        "Check logs folder for details.",
                "Application Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
