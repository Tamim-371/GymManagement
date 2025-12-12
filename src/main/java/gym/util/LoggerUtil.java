/**
 * LoggerUtil.java
 * Utility class for application logging (File I/O requirement)
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.util;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * LoggerUtil - Handles application logging to files and console
 * Demonstrates File I/O operations as required by the assignment
 */
public class LoggerUtil {

    // =========================================================================
    // CONSTANTS
    // =========================================================================

    // Log levels
    public static final int DEBUG = 0;
    public static final int INFO = 1;
    public static final int WARNING = 2;
    public static final int ERROR = 3;

    // Configuration
    private static final String LOG_FOLDER = "logs";
    private static final String LOG_FILE_PREFIX = "gym_system_";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Current log level (can be changed)
    private static int currentLogLevel = INFO;

    // Enable/disable console output
    private static boolean consoleOutput = true;

    // Enable/disable file output
    private static boolean fileOutput = true;

    // =========================================================================
    // LOG LEVEL MANAGEMENT
    // =========================================================================

    /**
     * Set the current log level
     * @param level Log level (DEBUG, INFO, WARNING, ERROR)
     */
    public static void setLogLevel(int level) {
        currentLogLevel = level;
    }

    /**
     * Get the current log level
     * @return current log level
     */
    public static int getLogLevel() {
        return currentLogLevel;
    }

    /**
     * Enable or disable console output
     * @param enabled true to enable
     */
    public static void setConsoleOutput(boolean enabled) {
        consoleOutput = enabled;
    }

    /**
     * Enable or disable file output
     * @param enabled true to enable
     */
    public static void setFileOutput(boolean enabled) {
        fileOutput = enabled;
    }

    // =========================================================================
    // LOGGING METHODS
    // =========================================================================

    /**
     * Log a debug message
     * @param message The message to log
     */
    public static void debug(String message) {
        log(DEBUG, "DEBUG", message);
    }

    /**
     * Log an info message
     * @param message The message to log
     */
    public static void info(String message) {
        log(INFO, "INFO", message);
    }

    /**
     * Log a warning message
     * @param message The message to log
     */
    public static void warning(String message) {
        log(WARNING, "WARNING", message);
    }

    /**
     * Log an error message
     * @param message The message to log
     */
    public static void error(String message) {
        log(ERROR, "ERROR", message);
    }

    /**
     * Log an error message with exception
     * @param message The message to log
     * @param e The exception
     */
    public static void error(String message, Throwable e) {
        log(ERROR, "ERROR", message + " - " + e.getMessage());
        if (fileOutput) {
            logException(e);
        }
    }

    // =========================================================================
    // CORE LOGGING IMPLEMENTATION
    // =========================================================================

    /**
     * Core log method
     * @param level Log level
     * @param levelStr Level string representation
     * @param message Message to log
     */
    private static void log(int level, String levelStr, String message) {
        // Check if message should be logged based on current level
        if (level < currentLogLevel) {
            return;
        }

        // Format the log message
        String timestamp = LocalDateTime.now().format(DATETIME_FORMAT);
        String logMessage = String.format("[%s] [%s] %s", timestamp, levelStr, message);

        // Output to console
        if (consoleOutput) {
            if (level >= ERROR) {
                System.err.println(logMessage);
            } else {
                System.out.println(logMessage);
            }
        }

        // Output to file
        if (fileOutput) {
            writeToFile(logMessage);
        }
    }

    /**
     * Write log message to file
     * @param message Message to write
     */
    private static void writeToFile(String message) {
        // Ensure log directory exists
        File logDir = new File(LOG_FOLDER);
        if (!logDir.exists()) {
            logDir.mkdirs();
        }

        // Create log file name with current date
        String dateStr = LocalDateTime.now().format(DATE_FORMAT);
        String logFileName = LOG_FOLDER + "/" + LOG_FILE_PREFIX + dateStr + ".log";

        // Write to file (append mode)
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFileName, true))) {
            writer.println(message);
        } catch (IOException e) {
            // Avoid infinite loop - only print to console
            System.err.println("Failed to write to log file: " + e.getMessage());
        }
    }

    /**
     * Log exception stack trace to file
     * @param e The exception
     */
    private static void logException(Throwable e) {
        // Ensure log directory exists
        File logDir = new File(LOG_FOLDER);
        if (!logDir.exists()) {
            logDir.mkdirs();
        }

        // Create log file name with current date
        String dateStr = LocalDateTime.now().format(DATE_FORMAT);
        String logFileName = LOG_FOLDER + "/" + LOG_FILE_PREFIX + dateStr + ".log";

        // Write exception to file
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFileName, true))) {
            e.printStackTrace(writer);
        } catch (IOException ex) {
            System.err.println("Failed to write exception to log file: " + ex.getMessage());
        }
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Log application startup
     */
    public static void logApplicationStart() {
        info("========================================");
        info("Gym Management System Started");
        info("Version: 1.0.0");
        info("Date: " + LocalDateTime.now().format(DATE_FORMAT));
        info("========================================");
    }

    /**
     * Log application shutdown
     */
    public static void logApplicationShutdown() {
        info("========================================");
        info("Gym Management System Shutdown");
        info("Date: " + LocalDateTime.now().format(DATETIME_FORMAT));
        info("========================================");
    }

    /**
     * Log user login
     * @param username The username
     */
    public static void logUserLogin(String username) {
        info("User logged in: " + username);
    }

    /**
     * Log user logout
     * @param username The username
     */
    public static void logUserLogout(String username) {
        info("User logged out: " + username);
    }

    /**
     * Log database operation
     * @param operation The operation (CREATE, READ, UPDATE, DELETE)
     * @param table The table name
     * @param recordId The record ID
     */
    public static void logDatabaseOperation(String operation, String table, int recordId) {
        debug("Database " + operation + " on " + table + " - ID: " + recordId);
    }

    /**
     * Get the current log file path
     * @return log file path
     */
    public static String getCurrentLogFilePath() {
        String dateStr = LocalDateTime.now().format(DATE_FORMAT);
        return LOG_FOLDER + "/" + LOG_FILE_PREFIX + dateStr + ".log";
    }

    /**
     * Clear old log files (older than specified days)
     * @param daysToKeep Number of days to keep logs
     */
    public static void clearOldLogs(int daysToKeep) {
        File logDir = new File(LOG_FOLDER);
        if (!logDir.exists() || !logDir.isDirectory()) {
            return;
        }

        File[] logFiles = logDir.listFiles((dir, name) -> name.startsWith(LOG_FILE_PREFIX) && name.endsWith(".log"));
        if (logFiles == null) {
            return;
        }

        long cutoffTime = System.currentTimeMillis() - (daysToKeep * 24L * 60L * 60L * 1000L);

        for (File file : logFiles) {
            if (file.lastModified() < cutoffTime) {
                if (file.delete()) {
                    info("Deleted old log file: " + file.getName());
                }
            }
        }
    }
}
