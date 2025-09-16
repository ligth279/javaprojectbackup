package com.scheduler.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/timetable_db";
    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASSWORD = "";

    // H2 Database for testing (fallback)
    private static final String H2_URL = "jdbc:h2:~/timetable_db;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
    private static final String H2_USER = "sa";
    private static final String H2_PASSWORD = "";

    private static boolean useH2 = false;

    static {
        // Try to load MySQL driver first
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL driver not found, falling back to H2 database.");
            useH2 = true;
            try {
                Class.forName("org.h2.Driver");
                System.out.println("H2 driver loaded successfully.");
            } catch (ClassNotFoundException e2) {
                throw new RuntimeException("Neither MySQL nor H2 driver found", e2);
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn;
        if (useH2) {
            conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
            initializeH2Database(conn);
        } else {
            try {
                conn = DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASSWORD);
            } catch (SQLException e) {
                System.out.println("MySQL connection failed, falling back to H2: " + e.getMessage());
                useH2 = true;
                try {
                    Class.forName("org.h2.Driver");
                    conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
                    initializeH2Database(conn);
                } catch (ClassNotFoundException e2) {
                    throw new SQLException("H2 driver not found", e2);
                }
            }
        }
        return conn;
    }

    private static void initializeH2Database(Connection conn) throws SQLException {
        // Create tables if they don't exist (simplified schema for H2)
        String[] createStatements = {
            "CREATE TABLE IF NOT EXISTS users (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "name VARCHAR(100) NOT NULL, " +
            "email VARCHAR(100) UNIQUE NOT NULL, " +
            "password VARCHAR(255) NOT NULL, " +
            "work_or_school VARCHAR(20), " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",

            "CREATE TABLE IF NOT EXISTS subjects (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "user_id INT NOT NULL, " +
            "name VARCHAR(100) NOT NULL, " +
            "code VARCHAR(20), " +
            "category VARCHAR(50), " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",

            "CREATE TABLE IF NOT EXISTS events (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "user_id INT NOT NULL, " +
            "title VARCHAR(100) NOT NULL, " +
            "start_date_time TIMESTAMP NOT NULL, " +
            "end_date_time TIMESTAMP NOT NULL, " +
            "description CLOB, " +
            "status VARCHAR(20) DEFAULT 'active', " +
            "priority VARCHAR(20) DEFAULT 'medium', " +
            "location VARCHAR(100), " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",

            "CREATE TABLE IF NOT EXISTS work (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "user_id INT NOT NULL, " +
            "date DATE NOT NULL, " +
            "start_time TIME NOT NULL, " +
            "end_time TIME NOT NULL, " +
            "company VARCHAR(100), " +
            "description CLOB, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",

            "CREATE TABLE IF NOT EXISTS sleep (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "user_id INT NOT NULL, " +
            "date DATE NOT NULL, " +
            "bed_time TIME NOT NULL, " +
            "wake_up_time TIME NOT NULL, " +
            "quality INT CHECK (quality >= 1 AND quality <= 5), " +
            "notes CLOB, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)"
        };

        try (Statement stmt = conn.createStatement()) {
            for (String sql : createStatements) {
                stmt.execute(sql);
            }
            System.out.println("H2 database initialized successfully!");
        }
    }

    public static boolean isUsingH2() {
        return useH2;
    }
}
