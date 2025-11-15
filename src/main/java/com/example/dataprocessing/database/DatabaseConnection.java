package com.example.dataprocessing.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection class for managing MySQL database connections using JDBC.
 * Demonstrates exception handling and connection management.
 */
public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/dataprocessing";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";
    
    private static DatabaseConnection instance;
    private Connection connection;

    /**
     * Private constructor for Singleton pattern
     */
    private DatabaseConnection() {
        // Private constructor to prevent instantiation
    }

    /**
     * Gets the singleton instance of DatabaseConnection
     * @return DatabaseConnection instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Establishes a connection to the MySQL database.
     * Demonstrates exception handling for database operations.
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                logger.info("Establishing database connection...");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                logger.info("Database connection established successfully");
            }
        } catch (SQLException e) {
            logger.error("Failed to establish database connection", e);
            throw new SQLException("Database connection failed: " + e.getMessage(), e);
        }
        return connection;
    }

    /**
     * Closes the database connection.
     * Demonstrates proper resource cleanup with exception handling.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing database connection", e);
        }
    }

    /**
     * Creates the database table if it doesn't exist.
     * 
     * @throws SQLException if table creation fails
     */
    public void createTableIfNotExists() throws SQLException {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS data_entries (
                id INT AUTO_INCREMENT PRIMARY KEY,
                category VARCHAR(100) NOT NULL,
                value DOUBLE NOT NULL,
                timestamp DATETIME NOT NULL,
                description VARCHAR(255),
                INDEX idx_category (category),
                INDEX idx_timestamp (timestamp)
            )
        """;

        try (Connection conn = getConnection();
             var statement = conn.createStatement()) {
            
            statement.executeUpdate(createTableSQL);
            logger.info("Database table created or already exists");
            
        } catch (SQLException e) {
            logger.error("Failed to create database table", e);
            throw new SQLException("Table creation failed: " + e.getMessage(), e);
        }
    }
}

