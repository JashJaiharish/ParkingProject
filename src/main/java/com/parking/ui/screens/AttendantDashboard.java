package com.parking.ui.screens;

import com.parking.service.SlotService;
import com.parking.ui.MainWindow;
import com.parking.ui.components.SlotStatusPanel;
import com.parking.util.Constants;

import javax.swing.*;
import java.awt.*;

/**
 * AttendantDashboard displays the parking zone status and quick action buttons
 */
public class AttendantDashboard extends JPanel {
    private MainWindow mainWindow;
    private SlotStatusPanel slotStatusPanel;
    private JLabel carAvailableLabel;
    private JLabel bikeAvailableLabel;
    private JLabel totalParkedLabel;
    private SlotService slotService;
    private Timer refreshTimer;

    public AttendantDashboard(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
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

        // Main content area with slots and summary
        JPanel mainContent = new JPanel(new BorderLayout());

        // Slot status display
        slotStatusPanel = new SlotStatusPanel();
        mainContent.add(slotStatusPanel, BorderLayout.CENTER);

        // Summary panel on the right
        JPanel summaryPanel = createSummaryPanel();
        mainContent.add(summaryPanel, BorderLayout.EAST);

        add(mainContent, BorderLayout.CENTER);

        // Bottom button panel
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Creates the top panel with title and user info
     */
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(50, 120, 200));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Attendant Dashboard - Parking Management");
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
     * Creates the summary panel
     */
    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10),
            BorderFactory.createTitledBorder("Summary")
        ));
        panel.setPreferredSize(new Dimension(200, 200));

        carAvailableLabel = new JLabel("Car Zone: 0/30");
        bikeAvailableLabel = new JLabel("Bike Zone: 0/20");
        totalParkedLabel = new JLabel("Total Parked: 0");

        panel.add(carAvailableLabel);
        panel.add(bikeAvailableLabel);
        panel.add(totalParkedLabel);
        panel.add(new JLabel(""));

        return panel;
    }

    /**
     * Creates the bottom button panel with quick actions
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton entryButton = new JButton("Record Entry");
        entryButton.addActionListener(e -> openVehicleEntryPanel());

        JButton exitButton = new JButton("Process Exit");
        exitButton.addActionListener(e -> openVehicleExitPanel());

        JButton reservationButton = new JButton("Make Reservation");
        reservationButton.addActionListener(e -> openReservationPanel());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> mainWindow.logout());

        panel.add(entryButton);
        panel.add(exitButton);
        panel.add(reservationButton);
        panel.add(logoutButton);

        return panel;
    }

    /**
     * Opens vehicle entry panel in a dialog
     */
    private void openVehicleEntryPanel() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Record Vehicle Entry", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Vehicle number
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Vehicle Number:"), gbc);
        JTextField vehicleNumberField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(vehicleNumberField, gbc);

        // Vehicle type
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Vehicle Type:"), gbc);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"CAR", "BIKE"});
        gbc.gridx = 1;
        panel.add(typeCombo, gbc);

        // Record button
        gbc.gridx = 1;
        gbc.gridy = 2;
        JButton recordButton = new JButton("Record Entry");
        recordButton.addActionListener(e -> {
            try {
                var vehicleService = new com.parking.service.VehicleService();
                String vehicleNumber = vehicleNumberField.getText().trim();
                String vehicleType = (String) typeCombo.getSelectedItem();

                if (vehicleNumber.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please enter vehicle number");
                    return;
                }

                String ticketNumber = vehicleService.processVehicleEntry(vehicleNumber, vehicleType);
                JOptionPane.showMessageDialog(dialog, "Entry recorded successfully!\nTicket: " + ticketNumber);
                dialog.dispose();
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        panel.add(recordButton, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    /**
     * Opens vehicle exit panel in a dialog
     */
    private void openVehicleExitPanel() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Process Vehicle Exit", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Ticket number input
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Ticket Number:"), gbc);
        JTextField ticketField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(ticketField, gbc);

        // Calculate button
        gbc.gridx = 1;
        gbc.gridy = 1;
        JButton calculateButton = new JButton("Calculate Fee");

        // Result display area
        JTextArea resultArea = new JTextArea(8, 40);
        resultArea.setEditable(false);
        resultArea.setBorder(BorderFactory.createTitledBorder("Parking Details"));

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(new JScrollPane(resultArea), gbc);

        // Confirm payment button
        gbc.gridy = 3;
        JButton confirmButton = new JButton("Confirm Payment");
        confirmButton.setEnabled(false);

        calculateButton.addActionListener(e -> {
            try {
                var vehicleService = new com.parking.service.VehicleService();
                String ticketNumber = ticketField.getText().trim();

                var exitData = vehicleService.processVehicleExit(ticketNumber);
                var vehicle = exitData.vehicle;

                StringBuilder details = new StringBuilder();
                details.append("Vehicle Number: ").append(vehicle.getVehicleNumber()).append("\n");
                details.append("Vehicle Type: ").append(vehicle.getVehicleType()).append("\n");
                details.append("Entry Time: ").append(vehicle.getEntryTime()).append("\n");
                details.append("Exit Time: ").append(vehicle.getExitTime()).append("\n");
                details.append("Duration (mins): ").append(vehicle.getDurationMinutes()).append("\n");
                details.append("Parking Fee: ₹").append(String.format("%.2f", vehicle.getParkingFee())).append("\n");

                if (exitData.lostTicketPenalty) {
                    details.append("Lost Ticket Penalty: ₹").append(Constants.LOST_TICKET_PENALTY).append("\n");
                    details.append("Total: ₹").append(String.format("%.2f", exitData.getTotalAmount())).append("\n");
                }

                resultArea.setText(details.toString());
                confirmButton.setEnabled(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        confirmButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(dialog, "Payment processed successfully!");
            dialog.dispose();
            refresh();
        });

        panel.add(calculateButton, gbc);

        gbc.gridy = 4;
        panel.add(confirmButton, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    /**
     * Opens reservation panel in a dialog
     */
    private void openReservationPanel() {
        JOptionPane.showMessageDialog(this, "Reservation feature - To be implemented");
    }

    /**
     * Refreshes dashboard data
     */
    public void refresh() {
        try {
            int carAvailable = slotService.countAvailableSlots(Constants.ZONE_CAR);
            int bikeAvailable = slotService.countAvailableSlots(Constants.ZONE_BIKE);
            var parkedVehicles = new com.parking.service.VehicleService().getAllParkedVehicles();

            carAvailableLabel.setText(String.format("Car Zone: %d/%d", carAvailable, Constants.CAR_ZONE_TOTAL_SLOTS));
            bikeAvailableLabel.setText(String.format("Bike Zone: %d/%d", bikeAvailable, Constants.BIKE_ZONE_TOTAL_SLOTS));
            totalParkedLabel.setText(String.format("Total Parked: %d", parkedVehicles.size()));

            slotStatusPanel.updateSlots();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Starts auto-refresh timer
     */
    private void startAutoRefresh() {
        refreshTimer = new Timer(Constants.ATTENDANT_DASHBOARD_REFRESH_SECONDS * 1000, e -> refresh());
        refreshTimer.start();
    }
}
