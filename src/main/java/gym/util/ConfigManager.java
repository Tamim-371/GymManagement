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


public class ConfigManager {



    private static final String CONFIG_FOLDER = "config";
    private static final String CONFIG_FILE = "app.properties";
    private static final String CONFIG_PATH = CONFIG_FOLDER + "/" + CONFIG_FILE;

    private static ConfigManager instance;

    private Properties properties;


    private ConfigManager() {
        properties = new Properties();
        loadConfiguration();
    }

    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }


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


    private void createDefaultConfiguration() {
        properties.setProperty("app.name", "Gym Management System");
        properties.setProperty("app.version", "1.0.0");
        properties.setProperty("app.author", "University Project Team");

        properties.setProperty("db.path", "database/gym_database.db");
        properties.setProperty("db.driver", "org.sqlite.JDBC");
        properties.setProperty("db.url.prefix", "jdbc:sqlite:");

        properties.setProperty("refresh.interval", "30000");
        properties.setProperty("expiry.check.interval", "60000");

        properties.setProperty("export.directory", "exports/");
        properties.setProperty("export.date.format", "yyyy-MM-dd_HH-mm-ss");

        properties.setProperty("log.directory", "logs/");
        properties.setProperty("log.level", "INFO");
        properties.setProperty("log.max.size", "10485760");

        properties.setProperty("ui.theme", "default");
        properties.setProperty("ui.table.row.height", "25");
        properties.setProperty("ui.date.format", "yyyy-MM-dd");
        properties.setProperty("ui.datetime.format", "yyyy-MM-dd HH:mm:ss");

        properties.setProperty("session.timeout", "3600000");

        saveConfiguration();
        LoggerUtil.info("Default configuration created");
    }


    public String getString(String key) {
        return properties.getProperty(key, "");
    }


    public String getString(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }


    public int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }


    public long getLong(String key, long defaultValue) {
        try {
            return Long.parseLong(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }


    public boolean getBoolean(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }


    public void setString(String key, String value) {
        properties.setProperty(key, value);
    }


    public void setInt(String key, int value) {
        properties.setProperty(key, String.valueOf(value));
    }


    public void setBoolean(String key, boolean value) {
        properties.setProperty(key, String.valueOf(value));
    }


    public String getAppName() {
        return getString("app.name", "Gym Management System");
    }


    public String getAppVersion() {
        return getString("app.version", "1.0.0");
    }


    public String getDatabasePath() {
        return getString("db.path", "database/gym_database.db");
    }


    public int getRefreshInterval() {
        return getInt("refresh.interval", 30000);
    }


    public int getExpiryCheckInterval() {
        return getInt("expiry.check.interval", 60000);
    }


    public String getExportDirectory() {
        return getString("export.directory", "exports/");
    }


    public String getLogDirectory() {
        return getString("log.directory", "logs/");
    }


    public String getDateFormat() {
        return getString("ui.date.format", "yyyy-MM-dd");
    }


    public String getDateTimeFormat() {
        return getString("ui.datetime.format", "yyyy-MM-dd HH:mm:ss");
    }


    public int getTableRowHeight() {
        return getInt("ui.table.row.height", 25);
    }


    public long getSessionTimeout() {
        return getLong("session.timeout", 3600000);
    }
}
