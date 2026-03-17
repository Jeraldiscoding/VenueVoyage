package com.example.data.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides a centralized SQLite database connection for the entire app.
 * All DAOs use this for `getConnection()`.
 */
public class DatabaseConfig {

    // Path to your SQLite DB file (relative to project root)
    private static final String URL = "jdbc:sqlite:./data/app.db";

    static {
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Failed to load SQL.", e);
        }
    }

    // Method that every DAO calls to get a new DB connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}

