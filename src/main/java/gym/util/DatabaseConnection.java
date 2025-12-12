/**
 * DatabaseConnection.java
 * Singleton class for managing SQLite database connections
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * DatabaseConnection - Manages SQLite database connections using Singleton pattern
 * Implements proper exception handling and resource management
 */
public class DatabaseConnection {

    // =========================================================================
    // CONSTANTS AND INSTANCE VARIABLES
    // =========================================================================

    // Database configuration
    private static final String DB_FOLDER = "database";
    private static final String DB_NAME = "gym_database.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_FOLDER + "/" + DB_NAME;
    private static final String DRIVER_CLASS = "org.sqlite.JDBC";

    // Singleton instance
    private static DatabaseConnection instance;
    private Connection connection;

    // =========================================================================
    // CONSTRUCTOR (Private for Singleton)
    // =========================================================================

    /**
     * Private constructor - ensures single instance
     */
    private DatabaseConnection() {
        try {
            // Load SQLite JDBC driver
            Class.forName(DRIVER_CLASS);
            LoggerUtil.info("SQLite JDBC driver loaded successfully");
        } catch (ClassNotFoundException e) {
            LoggerUtil.error("SQLite JDBC driver not found: " + e.getMessage());
            throw new RuntimeException("SQLite JDBC driver not found. Please add sqlite-jdbc.jar to classpath.", e);
        }
    }

    // =========================================================================
    // SINGLETON ACCESS
    // =========================================================================

    /**
     * Get the singleton instance of DatabaseConnection
     * @return DatabaseConnection instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    // =========================================================================
    // CONNECTION MANAGEMENT
    // =========================================================================

    /**
     * Get database connection
     * Creates new connection if none exists or if current one is closed
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        try {
            // Check if connection exists and is valid
            if (connection == null || connection.isClosed()) {
                // Ensure database directory exists
                createDatabaseDirectory();

                // Create new connection
                connection = DriverManager.getConnection(DB_URL);

                // Enable foreign keys for SQLite
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("PRAGMA foreign_keys = ON");
                }

                LoggerUtil.info("Database connection established successfully");
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to establish database connection: " + e.getMessage());
            throw e;
        }
        return connection;
    }

    /**
     * Close the database connection
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                LoggerUtil.info("Database connection closed successfully");
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error closing database connection: " + e.getMessage());
        } finally {
            connection = null;
        }
    }

    /**
     * Test if database connection is valid
     * @return true if connection is valid
     */
    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed() && conn.isValid(5);
        } catch (SQLException e) {
            LoggerUtil.error("Database connection test failed: " + e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // DATABASE INITIALIZATION
    // =========================================================================

    /**
     * Create database directory if it doesn't exist
     */
    private void createDatabaseDirectory() {
        File dbDir = new File(DB_FOLDER);
        if (!dbDir.exists()) {
            if (dbDir.mkdirs()) {
                LoggerUtil.info("Database directory created: " + DB_FOLDER);
            }
        }
    }

    /**
     * Initialize database schema from SQL file
     * @param schemaFilePath Path to the SQL schema file
     * @return true if initialization successful
     */
    public boolean initializeDatabase(String schemaFilePath) {
        File schemaFile = new File(schemaFilePath);

        if (!schemaFile.exists()) {
            LoggerUtil.error("Schema file not found: " + schemaFilePath);
            return false;
        }

        try {
            Connection conn = getConnection();
            StringBuilder sql = new StringBuilder();

            // Read SQL file
            try (BufferedReader reader = new BufferedReader(new FileReader(schemaFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    // Skip comments
                    String trimmedLine = line.trim();
                    if (trimmedLine.startsWith("--") || trimmedLine.isEmpty()) {
                        continue;
                    }
                    sql.append(line).append("\n");
                }
            }

            // Execute SQL statements
            String[] statements = sql.toString().split(";");
            try (Statement stmt = conn.createStatement()) {
                for (String statement : statements) {
                    String trimmed = statement.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }

            LoggerUtil.info("Database schema initialized successfully from: " + schemaFilePath);
            return true;

        } catch (SQLException | IOException e) {
            LoggerUtil.error("Failed to initialize database: " + e.getMessage());
            return false;
        }
    }

    /**
     * Initialize database with default schema
     * @return true if initialization successful
     */
    public boolean initializeDatabase() {
        return initializeDatabase(DB_FOLDER + "/schema.sql");
    }

    /**
     * Check if database tables exist
     * @return true if main tables exist
     */
    public boolean tablesExist() {
        try {
            Connection conn = getConnection();
            String checkQuery = "SELECT name FROM sqlite_master WHERE type='table' AND name='members'";
            try (Statement stmt = conn.createStatement();
                 var rs = stmt.executeQuery(checkQuery)) {
                return rs.next();
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error checking database tables: " + e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // TRANSACTION MANAGEMENT
    // =========================================================================

    /**
     * Begin a transaction
     * @throws SQLException if transaction start fails
     */
    public void beginTransaction() throws SQLException {
        Connection conn = getConnection();
        conn.setAutoCommit(false);
        LoggerUtil.debug("Transaction started");
    }

    /**
     * Commit the current transaction
     * @throws SQLException if commit fails
     */
    public void commit() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.commit();
            connection.setAutoCommit(true);
            LoggerUtil.debug("Transaction committed");
        }
    }

    /**
     * Rollback the current transaction
     */
    public void rollback() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.rollback();
                connection.setAutoCommit(true);
                LoggerUtil.debug("Transaction rolled back");
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error rolling back transaction: " + e.getMessage());
        }
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Get database URL
     * @return database URL string
     */
    public String getDatabaseUrl() {
        return DB_URL;
    }

    /**
     * Get database file path
     * @return database file path
     */
    public String getDatabasePath() {
        return DB_FOLDER + "/" + DB_NAME;
    }

    /**
     * Check if database file exists
     * @return true if database file exists
     */
    public boolean databaseFileExists() {
        File dbFile = new File(getDatabasePath());
        return dbFile.exists();
    }
}
