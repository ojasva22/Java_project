package com.example.billing.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

public class DatabaseInitializer {
    private static final Logger logger = Logger.getLogger(DatabaseInitializer.class.getName());

    public static void initializeDatabase() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {

            logger.info("Initializing database schema...");

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS CUSTOMER (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    mobile_number VARCHAR(20) NOT NULL UNIQUE,
                    email VARCHAR(255),
                    address VARCHAR(500),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS PRODUCT (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    description VARCHAR(1000),
                    unit_price DECIMAL(10,2) NOT NULL,
                    tax_rate DECIMAL(5,2) NOT NULL,
                    is_active BOOLEAN NOT NULL DEFAULT TRUE
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS INVOICE (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    invoice_number VARCHAR(50) NOT NULL UNIQUE,
                    customer_id BIGINT NOT NULL,
                    status VARCHAR(20) NOT NULL,
                    invoice_date DATE NOT NULL,
                    due_date DATE,
                    subtotal_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
                    tax_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
                    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
                    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
                    amount_paid DECIMAL(10,2) NOT NULL DEFAULT 0,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (customer_id) REFERENCES CUSTOMER(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS INVOICE_ITEM (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    invoice_id BIGINT NOT NULL,
                    product_id BIGINT NOT NULL,
                    quantity INT NOT NULL,
                    unit_price DECIMAL(10,2) NOT NULL,
                    line_subtotal DECIMAL(10,2) NOT NULL,
                    tax_rate DECIMAL(5,2) NOT NULL,
                    tax_amount DECIMAL(10,2) NOT NULL,
                    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
                    line_total DECIMAL(10,2) NOT NULL,
                    FOREIGN KEY (invoice_id) REFERENCES INVOICE(id) ON DELETE CASCADE,
                    FOREIGN KEY (product_id) REFERENCES PRODUCT(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS PAYMENT (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    invoice_id BIGINT NOT NULL,
                    payment_date DATE NOT NULL,
                    amount DECIMAL(10,2) NOT NULL,
                    method VARCHAR(20) NOT NULL,
                    reference_number VARCHAR(100),
                    FOREIGN KEY (invoice_id) REFERENCES INVOICE(id)
                )
            """);

            logger.info("Database schema initialized successfully.");

        } catch (SQLException e) {
            logger.severe("Failed to initialize database: " + e.getMessage());
            throw new RuntimeException("Database initialization failed", e);
        }
    }
}
