package com.example.billing;

import com.example.billing.config.DatabaseInitializer;
import com.example.billing.ui.MainWindow;

import javax.swing.*;
import java.util.logging.Logger;

public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        try {
            logger.info("Initializing database...");
            DatabaseInitializer.initializeDatabase();
            logger.info("Database initialized successfully.");
        } catch (Exception e) {
            logger.severe("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Failed to initialize database: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                logger.warning("Could not set system look and feel: " + e.getMessage());
            }

            MainWindow window = new MainWindow();
            window.setVisible(true);
            logger.info("Application started successfully.");
        });
    }
}
