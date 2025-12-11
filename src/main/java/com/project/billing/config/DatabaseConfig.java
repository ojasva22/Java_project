package com.example.billing.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

public class DatabaseConfig {
    private static final Logger logger = Logger.getLogger(DatabaseConfig.class.getName());

    private static final String H2_JDBC_URL = "jdbc:h2:file:./data/billing_db;AUTO_SERVER=TRUE";
    private static final String H2_DRIVER = "org.h2.Driver";
    private static final String H2_USER = "sa";
    private static final String H2_PASSWORD = "";

    private static boolean useMySQL = false;

    static {
        try {
            if (useMySQL) {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } else {
                Class.forName(H2_DRIVER);
            }
        } catch (ClassNotFoundException e) {
            logger.severe("Database driver not found: " + e.getMessage());
            throw new RuntimeException("Database driver initialization failed", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (useMySQL) {
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/billing_db?useSSL=false&serverTimezone=UTC",
                "root",
                "password"
            );
        } else {
            return DriverManager.getConnection(H2_JDBC_URL, H2_USER, H2_PASSWORD);
        }
    }

    public static Connection getTransactionalConnection() throws SQLException {
        Connection conn = getConnection();
        conn.setAutoCommit(false);
        return conn;
    }
}
