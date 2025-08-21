package com.produk.saw.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class for database connection management
 */
public class DatabaseUtil {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/produk_saw";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    private static final Logger LOGGER = Logger.getLogger(DatabaseUtil.class.getName());
    
    // Remove static connection - create new connections on demand
    
    /**
     * Get a connection to the database
     * @return Connection object
     */
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            LOGGER.log(Level.INFO, "Database connection established");
            return connection;
        } catch (ClassNotFoundException | SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error connecting to database", ex);
            throw new RuntimeException("Error connecting to database", ex);
        }
    }
    
    /**
     * Close the database connection
     * @param connection The connection to close
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                LOGGER.log(Level.INFO, "Database connection closed");
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "Error closing database connection", ex);
            }
        }
    }
}
