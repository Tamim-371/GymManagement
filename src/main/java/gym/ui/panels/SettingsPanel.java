/**
 * SettingsPanel.java
 * Panel for application settings and configuration
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.ui.panels;

import gym.util.ConfigManager;
import gym.util.DatabaseConnection;
import gym.util.LoggerUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

/**
 * SettingsPanel - Application settings interface
 */
public class SettingsPanel extends JPanel {

    private JTextField refreshIntervalField;
    private JTextField expiryCheckIntervalField;
    private JCheckBox autoRefreshCheckbox;
    private JLabel dbStatusLabel;
    private JLabel dbPathLabel;

    private JButton saveButton;
    private JButton resetButton;
    private JButton testDbButton;
    private JButton initDbButton;

    private ConfigManager configManager;

    public SettingsPanel() {
        configManager = ConfigManager.getInstance();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        createComponents();
        layoutComponents();
        addEventListeners();
        loadSettings();
    }

    private void createComponents() {
        refreshIntervalField = new JTextField(10);
        expiryCheckIntervalField = new JTextField(10);
        autoRefreshCheckbox = new JCheckBox("Enable Auto-refresh");

        dbStatusLabel = new JLabel("Unknown");
        dbPathLabel = new JLabel();

        saveButton = new JButton("Save Settings");
        resetButton = new JButton("Reset to Defaults");
        testDbButton = new JButton("Test Connection");
        initDbButton = new JButton("Initialize Database");
    }

    private void layoutComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        // Auto-refresh settings
        JPanel refreshPanel = new JPanel(new GridBagLayout());
        refreshPanel.setBorder(new TitledBorder("Auto-refresh Settings"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        refreshPanel.add(autoRefreshCheckbox, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        refreshPanel.add(new JLabel("Refresh Interval (ms):"), gbc);
        gbc.gridx = 1;
        refreshPanel.add(refreshIntervalField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        refreshPanel.add(new JLabel("Expiry Check Interval (ms):"), gbc);
        gbc.gridx = 1;
        refreshPanel.add(expiryCheckIntervalField, gbc);

        // Database settings
        JPanel dbPanel = new JPanel(new GridBagLayout());
        dbPanel.setBorder(new TitledBorder("Database Settings"));

        gbc.gridx = 0; gbc.gridy = 0;
        dbPanel.add(new JLabel("Database Path:"), gbc);
        gbc.gridx = 1;
        dbPanel.add(dbPathLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dbPanel.add(new JLabel("Connection Status:"), gbc);
        gbc.gridx = 1;
        dbPanel.add(dbStatusLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dbPanel.add(testDbButton, gbc);
        gbc.gridx = 1;
        dbPanel.add(initDbButton, gbc);

        // About section
        JPanel aboutPanel = new JPanel(new BorderLayout());
        aboutPanel.setBorder(new TitledBorder("About"));

        JTextArea aboutText = new JTextArea();
        aboutText.setEditable(false);
        aboutText.setBackground(getBackground());
        aboutText.setText(
                "Gym Management System v1.0.0\n\n" +
                        "A comprehensive gym management solution built with:\n" +
                        "- Java Swing GUI\n" +
                        "- SQLite Database (JDBC)\n" +
                        "- Collections Framework\n" +
                        "- File I/O Operations\n" +
                        "- Multithreading\n\n" +
                        "University Project - 2024\n"
        );
        aboutPanel.add(aboutText, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(saveButton);
        buttonPanel.add(resetButton);

        // Add all panels
        mainPanel.add(refreshPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(dbPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(aboutPanel);

        add(mainPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addEventListeners() {
        saveButton.addActionListener(e -> saveSettings());
        resetButton.addActionListener(e -> resetSettings());
        testDbButton.addActionListener(e -> testDatabaseConnection());
        initDbButton.addActionListener(e -> initializeDatabase());
    }

    private void loadSettings() {
        refreshIntervalField.setText(String.valueOf(configManager.getRefreshInterval()));
        expiryCheckIntervalField.setText(String.valueOf(configManager.getExpiryCheckInterval()));
        autoRefreshCheckbox.setSelected(true);

        DatabaseConnection db = DatabaseConnection.getInstance();
        dbPathLabel.setText(db.getDatabasePath());

        updateDbStatus();
    }

    private void saveSettings() {
        try {
            int refreshInterval = Integer.parseInt(refreshIntervalField.getText());
            int expiryInterval = Integer.parseInt(expiryCheckIntervalField.getText());

            if (refreshInterval < 5000 || expiryInterval < 5000) {
                JOptionPane.showMessageDialog(this,
                        "Intervals must be at least 5000ms (5 seconds)",
                        "Invalid Value", JOptionPane.WARNING_MESSAGE);
                return;
            }

            configManager.setInt("refresh.interval", refreshInterval);
            configManager.setInt("expiry.check.interval", expiryInterval);
            configManager.saveConfiguration();

            JOptionPane.showMessageDialog(this,
                    "Settings saved successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            LoggerUtil.info("Settings saved");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numbers for intervals",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetSettings() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Reset all settings to defaults?",
                "Confirm Reset", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            refreshIntervalField.setText("30000");
            expiryCheckIntervalField.setText("60000");
            autoRefreshCheckbox.setSelected(true);

            configManager.setInt("refresh.interval", 30000);
            configManager.setInt("expiry.check.interval", 60000);
            configManager.saveConfiguration();

            JOptionPane.showMessageDialog(this,
                    "Settings reset to defaults",
                    "Reset Complete", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void testDatabaseConnection() {
        DatabaseConnection db = DatabaseConnection.getInstance();

        if (db.testConnection()) {
            dbStatusLabel.setText("Connected");
            dbStatusLabel.setForeground(new Color(39, 174, 96));
            JOptionPane.showMessageDialog(this,
                    "Database connection successful!",
                    "Connection Test", JOptionPane.INFORMATION_MESSAGE);
        } else {
            dbStatusLabel.setText("Failed");
            dbStatusLabel.setForeground(new Color(231, 76, 60));
            JOptionPane.showMessageDialog(this,
                    "Database connection failed!",
                    "Connection Test", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initializeDatabase() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "This will reinitialize the database and may overwrite existing data.\nContinue?",
                "Confirm Initialize", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            DatabaseConnection db = DatabaseConnection.getInstance();

            if (db.initializeDatabase()) {
                JOptionPane.showMessageDialog(this,
                        "Database initialized successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                updateDbStatus();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Database initialization failed.\nPlease check the schema.sql file.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateDbStatus() {
        DatabaseConnection db = DatabaseConnection.getInstance();

        if (db.testConnection()) {
            if (db.tablesExist()) {
                dbStatusLabel.setText("Connected - Tables OK");
                dbStatusLabel.setForeground(new Color(39, 174, 96));
            } else {
                dbStatusLabel.setText("Connected - Tables Missing");
                dbStatusLabel.setForeground(new Color(241, 196, 15));
            }
        } else {
            dbStatusLabel.setText("Disconnected");
            dbStatusLabel.setForeground(new Color(231, 76, 60));
        }
    }

    public void refreshData() {
        loadSettings();
    }
}
