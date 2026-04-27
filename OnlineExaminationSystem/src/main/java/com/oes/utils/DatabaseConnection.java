package com.oes.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Connection Manager
 * Handles all database connections for the Online Examination System
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
public class DatabaseConnection {
    
    // Database Configuration
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/online_exam_system";
    private static final String USER = "root";
    private static final String PASSWORD = "ayan9819"; // Change to your MySQL password
    
    /**
     * Static block to load MySQL JDBC driver
     */
    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }
    
    /**
     * Get database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Database connection failed!");
            e.printStackTrace();
            throw e;
        }
    }
    
    /**
     * Close database resources
     * @param connection Database connection to close
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
