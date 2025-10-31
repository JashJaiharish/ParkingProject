package com.parking.ui.screens;

import com.parking.service.ReportingService;
import com.parking.service.SlotService;
import com.parking.ui.MainWindow;
import com.parking.ui.components.SlotStatusPanel;
import com.parking.util.Constants;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * AdminDashboard displays parking analytics and reports
 */
public class AdminDashboard extends JPanel {
    private MainWindow mainWindow;
    private SlotStatusPanel slotStatusPanel;
    private ReportingService reportingService;
    private SlotService slotService;
    private JSpinner dateSpinner;
    private JTextArea reportArea;
    private Timer refreshTimer;

    public AdminDashboard(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.reportingService = new ReportingService();
        this.slotService = new SlotService();
        initializeUI();
        startAutoRefresh();
    }

    /**
     * Initializes the dashboard UI
     */
    private void initializeUI() {
        setLayout(new BorderLayout());

        // Top menu bar
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // Main content with slots and reports
        JPanel mainContent = new JPanel(new BorderLayout());

        // Slot status display
        slotStatusPanel = new SlotStatusPanel();
        mainContent.add(slotStatusPanel, BorderLayout.CENTER);

        // Report section
        JPanel reportPanel = createReportPanel();
        mainContent.add(reportPanel, BorderLayout.SOUTH);

        add(mainContent, BorderLayout.CENTER);

        // Bottom button panel
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Creates the top panel with title
     */
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(50, 120, 200));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Administrator Dashboard - Reports & Analytics");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel("User: " + com.parking.util.SessionManager.getInstance().getCurrentUsername());
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        userLabel.setForeground(Color.WHITE);

        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(userLabel, BorderLayout.EAST);

        return panel;
    }

    /**
     * Creates the report panel
     */
    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Daily Reports"));
        panel.setPreferredSize(new Dimension(0, 250));

        // Date selector
        JPanel datePanel = new JPanel();
        datePanel.add(new JLabel("Select Date:"));
        dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.addChangeListener(e -> generateReport());
        datePanel.add(dateSpinner);

        panel.add(datePanel, BorderLayout.NORTH);

        // Report display
        reportArea = new JTextArea(10, 60);
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Courier", Font.PLAIN, 11));
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        return panel;
    }

    /**
     * Creates the bottom button panel
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton exportButton = new JButton("Export Report");
        exportButton.addActionListener(e -> exportReport());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> mainWindow.logout());

        panel.add(exportButton);
        panel.add(new JLabel(""));
        panel.add(logoutButton);

        return panel;
    }

    /**
     * Generates report for selected date
     */
    private void generateReport() {
        try {
            java.util.Date selectedDate = (java.util.Date) dateSpinner.getValue();
            LocalDateTime date = selectedDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();

            ReportingService.DailyReport report = reportingService.getDailyReport(date);

            StringBuilder sb = new StringBuilder();
            sb.append("===== DAILY PARKING REPORT =====\n");
            sb.append(String.format("Date: %s\n\n", date.toLocalDate()));
            sb.append(String.format("Total Daily Earnings: ₹%.2f\n", report.totalEarnings));
            sb.append(String.format("Vehicles Parked: %d\n", report.vehiclesParked));
            sb.append(String.format("Average Parking Duration: %.2f minutes\n\n", report.avgParkingDuration));
            sb.append("Zone Usage Rates:\n");
            sb.append(String.format("  Car Zone: %.2f%%\n", report.carUsageRate));
            sb.append(String.format("  Bike Zone: %.2f%%\n", report.bikeUsageRate));

            // Slot status
            int carAvailable = slotService.countAvailableSlots(Constants.ZONE_CAR);
            int bikeAvailable = slotService.countAvailableSlots(Constants.ZONE_BIKE);
            sb.append("\nCurrent Slot Status:\n");
            sb.append(String.format("  Car Zone: %d/%d available\n", carAvailable, Constants.CAR_ZONE_TOTAL_SLOTS));
            sb.append(String.format("  Bike Zone: %d/%d available\n", bikeAvailable, Constants.BIKE_ZONE_TOTAL_SLOTS));

            reportArea.setText(sb.toString());
        } catch (Exception ex) {
            reportArea.setText("Error generating report: " + ex.getMessage());
        }
    }

    /**
     * Exports report to file
     */
    private void exportReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDefaultExtension("txt");
        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                java.io.FileWriter writer = new java.io.FileWriter(file);
                writer.write(reportArea.getText());
                writer.close();
                JOptionPane.showMessageDialog(this, "Report exported successfully to: " + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error exporting report: " + ex.getMessage());
            }
        }
    }

    /**
     * Refreshes dashboard
     */
    public void refresh() {
        try {
            slotStatusPanel.updateSlots();
            generateReport();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Starts auto-refresh timer
     */
    private void startAutoRefresh() {
        refreshTimer = new Timer(Constants.ATTENDANT_DASHBOARD_REFRESH_SECONDS * 1000, e -> {
            try {
                slotStatusPanel.updateSlots();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        refreshTimer.start();
    }
}
