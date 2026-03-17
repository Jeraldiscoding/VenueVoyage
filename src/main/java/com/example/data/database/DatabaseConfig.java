package com.example.data.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String DB_PATH = "data/app.db";
    private static final String URL = "jdbc:sqlite:" + DB_PATH;


    static {
        try {
            Class.forName("org.sqlite.JDBC"); // ensures driver is loaded
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Failed to load SQLite JDBC driver", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}

