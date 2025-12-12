/**
 * LoginFrame.java
 * Login screen for the Gym Management System
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.ui;

import gym.model.User;
import gym.service.AuthService;
import gym.threads.BackgroundDataLoader;
import gym.util.LoggerUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * LoginFrame - User login interface with authentication
 * Demonstrates Swing GUI and Event Handling
 */
public class LoginFrame extends JFrame {

    // =========================================================================
    // GUI COMPONENTS
    // =========================================================================

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton exitButton;
    private JLabel statusLabel;
    private JProgressBar loadingProgressBar;
    private JLabel loadingLabel;

    // =========================================================================
    // SERVICES
    // =========================================================================

    private AuthService authService;

    // =========================================================================
    // CONSTANTS
    // =========================================================================

    private static final int FRAME_WIDTH = 450;
    private static final int FRAME_HEIGHT = 400;
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color TEXT_COLOR = new Color(44, 62, 80);

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructor - creates and displays the login frame
     */
    public LoginFrame() {
        authService = new AuthService();
        initializeFrame();
        createComponents();
        layoutComponents();
        addEventListeners();

        LoggerUtil.info("LoginFrame initialized");
    }

    // =========================================================================
    // FRAME INITIALIZATION
    // =========================================================================

    /**
     * Initialize frame properties
     */
    private void initializeFrame() {
        setTitle("Gym Management System - Login");
        setSize(FRAME_WIDTH, FRAME_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BACKGROUND_COLOR);
    }

    // =========================================================================
    // COMPONENT CREATION
    // =========================================================================

    /**
     * Create all GUI components
     */
    private void createComponents() {
        // Username field
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                new EmptyBorder(8, 10, 8, 10)
        ));

        // Password field
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                new EmptyBorder(8, 10, 8, 10)
        ));

        // Login button
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(PRIMARY_COLOR);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(120, 40));

        // Exit button
        exitButton = new JButton("Exit");
        exitButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        exitButton.setBackground(new Color(149, 165, 166));
        exitButton.setForeground(Color.WHITE);
        exitButton.setFocusPainted(false);
        exitButton.setBorderPainted(false);
        exitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exitButton.setPreferredSize(new Dimension(120, 40));

        // Status label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(231, 76, 60));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Loading progress bar
        loadingProgressBar = new JProgressBar(0, 100);
        loadingProgressBar.setStringPainted(true);
        loadingProgressBar.setVisible(false);
        loadingProgressBar.setPreferredSize(new Dimension(300, 25));

        // Loading label
        loadingLabel = new JLabel(" ");
        loadingLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        loadingLabel.setForeground(TEXT_COLOR);
        loadingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        loadingLabel.setVisible(false);
    }

    // =========================================================================
    // LAYOUT
    // =========================================================================

    /**
     * Layout all components
     */
    private void layoutComponents() {
        setLayout(new BorderLayout());

        // Main panel with padding
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(BACKGROUND_COLOR);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("GYM MANAGEMENT");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("SYSTEM");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitleLabel.setForeground(TEXT_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitleLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username label
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        usernameLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(usernameLabel, gbc);

        // Username field
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        formPanel.add(usernameField, gbc);

        // Password label
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(passwordLabel, gbc);

        // Password field
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        formPanel.add(passwordField, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.add(loginButton);
        buttonPanel.add(exitButton);

        // Status panel
        JPanel statusPanel = new JPanel();
        statusPanel.setBackground(BACKGROUND_COLOR);
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loadingProgressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        loadingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusPanel.add(statusLabel);
        statusPanel.add(Box.createVerticalStrut(10));
        statusPanel.add(loadingProgressBar);
        statusPanel.add(Box.createVerticalStrut(5));
        statusPanel.add(loadingLabel);

        // Footer panel
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(BACKGROUND_COLOR);
        JLabel footerLabel = new JLabel("Default: admin / admin123");
        footerLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        footerLabel.setForeground(new Color(149, 165, 166));
        footerPanel.add(footerLabel);

        // Add all panels to main panel
        mainPanel.add(titlePanel);
        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(statusPanel);
        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(footerPanel);

        add(mainPanel, BorderLayout.CENTER);
    }

    // =========================================================================
    // EVENT LISTENERS
    // =========================================================================

    /**
     * Add event listeners to components
     */
    private void addEventListeners() {
        // Login button action
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });

        // Exit button action
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        // Enter key on password field
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });

        // Enter key on username field
        usernameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    passwordField.requestFocus();
                }
            }
        });

        // Button hover effects
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(PRIMARY_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(PRIMARY_COLOR);
            }
        });
    }

    // =========================================================================
    // LOGIN LOGIC
    // =========================================================================

    /**
     * Perform login authentication
     */
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Validate input
        if (username.isEmpty()) {
            showError("Please enter your username");
            usernameField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            showError("Please enter your password");
            passwordField.requestFocus();
            return;
        }

        // Disable login button during authentication
        loginButton.setEnabled(false);
        statusLabel.setText("Authenticating...");
        statusLabel.setForeground(TEXT_COLOR);

        // Perform authentication
        User user = authService.login(username, password);

        if (user != null) {
            // Login successful - show loading progress
            showLoadingProgress();
            loadApplication(user);
        } else {
            // Login failed
            showError("Invalid username or password");
            passwordField.setText("");
            passwordField.requestFocus();
            loginButton.setEnabled(true);
        }
    }

    /**
     * Show loading progress bar
     */
    private void showLoadingProgress() {
        statusLabel.setText("Login successful!");
        statusLabel.setForeground(new Color(39, 174, 96));
        loadingProgressBar.setVisible(true);
        loadingLabel.setVisible(true);
        loadingProgressBar.setValue(0);
    }

    /**
     * Load application data in background
     * @param user Logged in user
     */
    private void loadApplication(User user) {
        // Create background data loader
        BackgroundDataLoader loader = new BackgroundDataLoader(
                new BackgroundDataLoader.LoadingProgressListener() {
                    @Override
                    public void onProgressUpdate(int progress, String message) {
                        loadingProgressBar.setValue(progress);
                        loadingLabel.setText(message);
                    }

                    @Override
                    public void onLoadingComplete(boolean success, String message) {
                        if (success) {
                            // Open main dashboard
                            SwingUtilities.invokeLater(() -> {
                                MainDashboard dashboard = new MainDashboard(user);
                                dashboard.setVisible(true);
                                dispose(); // Close login frame
                            });
                        } else {
                            showError(message);
                            loginButton.setEnabled(true);
                            loadingProgressBar.setVisible(false);
                            loadingLabel.setVisible(false);
                        }
                    }
                }
        );

        // Execute loader
        loader.execute();
    }

    /**
     * Show error message
     * @param message Error message
     */
    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setForeground(new Color(231, 76, 60));
    }

    // =========================================================================
    // MAIN METHOD (for testing)
    // =========================================================================

    /**
     * Main method for testing
     */
    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Create and show login frame
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
