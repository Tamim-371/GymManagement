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


public class LoggerUtil {


    public static final int DEBUG = 0;
    public static final int INFO = 1;
    public static final int WARNING = 2;
    public static final int ERROR = 3;

    private static final String LOG_FOLDER = "logs";
    private static final String LOG_FILE_PREFIX = "gym_system_";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static int currentLogLevel = INFO;

    private static boolean consoleOutput = true;

    private static boolean fileOutput = true;


    public static void setLogLevel(int level) {
        currentLogLevel = level;
    }


    public static int getLogLevel() {
        return currentLogLevel;
    }


    public static void setConsoleOutput(boolean enabled) {
        consoleOutput = enabled;
    }


    public static void setFileOutput(boolean enabled) {
        fileOutput = enabled;
    }


    public static void debug(String message) {
        log(DEBUG, "DEBUG", message);
    }


    public static void info(String message) {
        log(INFO, "INFO", message);
    }


    public static void warning(String message) {
        log(WARNING, "WARNING", message);
    }


    public static void error(String message) {
        log(ERROR, "ERROR", message);
    }


    public static void error(String message, Throwable e) {
        log(ERROR, "ERROR", message + " - " + e.getMessage());
        if (fileOutput) {
            logException(e);
        }
    }


    private static void log(int level, String levelStr, String message) {
        if (level < currentLogLevel) {
            return;
        }

        String timestamp = LocalDateTime.now().format(DATETIME_FORMAT);
        String logMessage = String.format("[%s] [%s] %s", timestamp, levelStr, message);

        if (consoleOutput) {
            if (level >= ERROR) {
                System.err.println(logMessage);
            } else {
                System.out.println(logMessage);
            }
        }

        if (fileOutput) {
            writeToFile(logMessage);
        }
    }


    private static void writeToFile(String message) {
        File logDir = new File(LOG_FOLDER);
        if (!logDir.exists()) {
            logDir.mkdirs();
        }

        String dateStr = LocalDateTime.now().format(DATE_FORMAT);
        String logFileName = LOG_FOLDER + "/" + LOG_FILE_PREFIX + dateStr + ".log";

        try (PrintWriter writer = new PrintWriter(new FileWriter(logFileName, true))) {
            writer.println(message);
        } catch (IOException e) {
            System.err.println("Failed to write to log file: " + e.getMessage());
        }
    }


    private static void logException(Throwable e) {
        File logDir = new File(LOG_FOLDER);
        if (!logDir.exists()) {
            logDir.mkdirs();
        }

        String dateStr = LocalDateTime.now().format(DATE_FORMAT);
        String logFileName = LOG_FOLDER + "/" + LOG_FILE_PREFIX + dateStr + ".log";

        try (PrintWriter writer = new PrintWriter(new FileWriter(logFileName, true))) {
            e.printStackTrace(writer);
        } catch (IOException ex) {
            System.err.println("Failed to write exception to log file: " + ex.getMessage());
        }
    }


    public static void logApplicationStart() {
        info("========================================");
        info("Gym Management System Started");
        info("Version: 1.0.0");
        info("Date: " + LocalDateTime.now().format(DATE_FORMAT));
        info("========================================");
    }


    public static void logApplicationShutdown() {
        info("========================================");
        info("Gym Management System Shutdown");
        info("Date: " + LocalDateTime.now().format(DATETIME_FORMAT));
        info("========================================");
    }


    public static void logUserLogin(String username) {
        info("User logged in: " + username);
    }


    public static void logUserLogout(String username) {
        info("User logged out: " + username);
    }


    public static void logDatabaseOperation(String operation, String table, int recordId) {
        debug("Database " + operation + " on " + table + " - ID: " + recordId);
    }


    public static String getCurrentLogFilePath() {
        String dateStr = LocalDateTime.now().format(DATE_FORMAT);
        return LOG_FOLDER + "/" + LOG_FILE_PREFIX + dateStr + ".log";
    }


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
