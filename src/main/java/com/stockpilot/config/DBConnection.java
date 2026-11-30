package com.stockpilot.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        String host = required("DB_HOST");
        String port = env("DB_PORT", "3306");
        String database = required("DB_NAME");
        String user = required("DB_USER");
        String password = required("DB_PASSWORD");
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?sslMode=REQUIRED&serverTimezone=UTC";
        return DriverManager.getConnection(url, user, password);
    }

    private static String required(String key) throws SQLException {
        String value = System.getenv(key);
        if (value == null || value.isBlank())
            throw new SQLException("Missing required environment variable: " + key);
        return value.trim();
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
