/**
 * ConfigManager.java
 * Utility class for managing application configuration (File I/O requirement)
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigManager - Handles loading and saving application configuration
 * from/to properties files. Demonstrates File I/O operations.
 */
public class ConfigManager {

    // =========================================================================
    // CONSTANTS AND INSTANCE VARIABLES
    // =========================================================================

    private static final String CONFIG_FOLDER = "config";
    private static final String CONFIG_FILE = "app.properties";
    private static final String CONFIG_PATH = CONFIG_FOLDER + "/" + CONFIG_FILE;

    // Singleton instance
    private static ConfigManager instance;

    // Properties object to hold configuration
    private Properties properties;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Private constructor for singleton pattern
     */
    private ConfigManager() {
        properties = new Properties();
        loadConfiguration();
    }

    // =========================================================================
    // SINGLETON ACCESS
    // =========================================================================

    /**
     * Get singleton instance
     * @return ConfigManager instance
     */
    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    // =========================================================================
    // CONFIGURATION LOADING AND SAVING
    // =========================================================================

    /**
     * Load configuration from properties file
     */
    public void loadConfiguration() {
        File configFile = new File(CONFIG_PATH);

        if (!configFile.exists()) {
            LoggerUtil.warning("Configuration file not found. Creating default configuration.");
            createDefaultConfiguration();
            return;
        }

        try (FileInputStream fis = new FileInputStream(configFile)) {
            properties.load(fis);
            LoggerUtil.info("Configuration loaded successfully from: " + CONFIG_PATH);
        } catch (IOException e) {
            LoggerUtil.error("Failed to load configuration: " + e.getMessage());
            createDefaultConfiguration();
        }
    }

    /**
     * Save current configuration to properties file
     * @return true if save successful
     */
    public boolean saveConfiguration() {
        // Ensure config directory exists
        File configDir = new File(CONFIG_FOLDER);
        if (!configDir.exists()) {
            configDir.mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(CONFIG_PATH)) {
            properties.store(fos, "Gym Management System Configuration");
            LoggerUtil.info("Configuration saved successfully to: " + CONFIG_PATH);
            return true;
        } catch (IOException e) {
            LoggerUtil.error("Failed to save configuration: " + e.getMessage());
            return false;
        }
    }

    /**
     * Create default configuration
     */
    private void createDefaultConfiguration() {
        // Application settings
        properties.setProperty("app.name", "Gym Management System");
        properties.setProperty("app.version", "1.0.0");
        properties.setProperty("app.author", "University Project Team");

        // Database settings
        properties.setProperty("db.path", "database/gym_database.db");
        properties.setProperty("db.driver", "org.sqlite.JDBC");
        properties.setProperty("db.url.prefix", "jdbc:sqlite:");

        // Auto-refresh settings (milliseconds)
        properties.setProperty("refresh.interval", "30000");
        properties.setProperty("expiry.check.interval", "60000");

        // Export settings
        properties.setProperty("export.directory", "exports/");
        properties.setProperty("export.date.format", "yyyy-MM-dd_HH-mm-ss");

        // Logging settings
        properties.setProperty("log.directory", "logs/");
        properties.setProperty("log.level", "INFO");
        properties.setProperty("log.max.size", "10485760");

        // UI settings
        properties.setProperty("ui.theme", "default");
        properties.setProperty("ui.table.row.height", "25");
        properties.setProperty("ui.date.format", "yyyy-MM-dd");
        properties.setProperty("ui.datetime.format", "yyyy-MM-dd HH:mm:ss");

        // Session settings
        properties.setProperty("session.timeout", "3600000");

        // Save default configuration
        saveConfiguration();
        LoggerUtil.info("Default configuration created");
    }

    // =========================================================================
    // GETTERS FOR CONFIGURATION VALUES
    // =========================================================================

    /**
     * Get string property
     * @param key Property key
     * @return Property value or empty string
     */
    public String getString(String key) {
        return properties.getProperty(key, "");
    }

    /**
     * Get string property with default value
     * @param key Property key
     * @param defaultValue Default value if not found
     * @return Property value
     */
    public String getString(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Get integer property
     * @param key Property key
     * @param defaultValue Default value if not found or invalid
     * @return Property value as integer
     */
    public int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Get long property
     * @param key Property key
     * @param defaultValue Default value if not found or invalid
     * @return Property value as long
     */
    public long getLong(String key, long defaultValue) {
        try {
            return Long.parseLong(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Get boolean property
     * @param key Property key
     * @param defaultValue Default value if not found
     * @return Property value as boolean
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    // =========================================================================
    // SETTERS FOR CONFIGURATION VALUES
    // =========================================================================

    /**
     * Set string property
     * @param key Property key
     * @param value Property value
     */
    public void setString(String key, String value) {
        properties.setProperty(key, value);
    }

    /**
     * Set integer property
     * @param key Property key
     * @param value Property value
     */
    public void setInt(String key, int value) {
        properties.setProperty(key, String.valueOf(value));
    }

    /**
     * Set boolean property
     * @param key Property key
     * @param value Property value
     */
    public void setBoolean(String key, boolean value) {
        properties.setProperty(key, String.valueOf(value));
    }

    // =========================================================================
    // CONVENIENCE METHODS FOR COMMON SETTINGS
    // =========================================================================

    /**
     * Get application name
     * @return Application name
     */
    public String getAppName() {
        return getString("app.name", "Gym Management System");
    }

    /**
     * Get application version
     * @return Application version
     */
    public String getAppVersion() {
        return getString("app.version", "1.0.0");
    }

    /**
     * Get database path
     * @return Database file path
     */
    public String getDatabasePath() {
        return getString("db.path", "database/gym_database.db");
    }

    /**
     * Get refresh interval
     * @return Refresh interval in milliseconds
     */
    public int getRefreshInterval() {
        return getInt("refresh.interval", 30000);
    }

    /**
     * Get expiry check interval
     * @return Expiry check interval in milliseconds
     */
    public int getExpiryCheckInterval() {
        return getInt("expiry.check.interval", 60000);
    }

    /**
     * Get export directory
     * @return Export directory path
     */
    public String getExportDirectory() {
        return getString("export.directory", "exports/");
    }

    /**
     * Get log directory
     * @return Log directory path
     */
    public String getLogDirectory() {
        return getString("log.directory", "logs/");
    }

    /**
     * Get date format
     * @return Date format pattern
     */
    public String getDateFormat() {
        return getString("ui.date.format", "yyyy-MM-dd");
    }

    /**
     * Get datetime format
     * @return Datetime format pattern
     */
    public String getDateTimeFormat() {
        return getString("ui.datetime.format", "yyyy-MM-dd HH:mm:ss");
    }

    /**
     * Get table row height
     * @return Row height in pixels
     */
    public int getTableRowHeight() {
        return getInt("ui.table.row.height", 25);
    }

    /**
     * Get session timeout
     * @return Session timeout in milliseconds
     */
    public long getSessionTimeout() {
        return getLong("session.timeout", 3600000);
    }
}
