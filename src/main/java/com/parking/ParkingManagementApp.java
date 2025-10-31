package com.parking;

import com.parking.ui.MainWindow;
import com.parking.util.DatabaseConnection;

import javax.swing.*;

/**
 * ParkingManagementApp is the main entry point for the Smart Parking Management System
 */
public class ParkingManagementApp {

    public static void main(String[] args) {
        // Initialize database connection
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();

        // Test database connection
        if (!dbConnection.testConnection()) {
            JOptionPane.showMessageDialog(null,
                "Failed to connect to database. Please ensure:\n" +
                "1. MySQL server is running\n" +
                "2. Database 'parking_db' exists\n" +
                "3. Configuration in application.properties is correct",
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Create and display main window on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            MainWindow mainWindow = new MainWindow();
            mainWindow.setVisible(true);
        });
    }
}
