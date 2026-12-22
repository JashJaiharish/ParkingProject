package com.parking.ui.screens;

import com.parking.service.ReportingService;
import com.parking.service.SlotService;
import com.parking.service.UserService;
import com.parking.ui.MainWindow;
import com.parking.ui.components.SlotStatusPanel;
import com.parking.util.Constants;
import com.parking.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.security.SecureRandom;
import java.util.Base64;
import java.time.LocalDateTime;

/**
 * AdminDashboard displays parking analytics and reports
 */
public class AdminDashboard extends JPanel {
    private MainWindow mainWindow;
    private SlotStatusPanel slotStatusPanel;
    private ReportingService reportingService;
    private SlotService slotService;
    private UserService userService;
    private JSpinner dateSpinner;
    private JTextArea reportArea;
    private Timer refreshTimer;

    public AdminDashboard(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.reportingService = new ReportingService();
        this.slotService = new SlotService();
        this.userService = new UserService();
        initializeUI();
        startAutoRefresh();
    }

    /**
     * Shows a dialog to reset a user's password (admin action).
     * Generates a secure temporary password, updates the user password, and shows it to the admin.
     */
    private void showResetPasswordDialog() {
        try {
            String username = JOptionPane.showInputDialog(this, "Enter username to reset password:", "Reset Password", JOptionPane.PLAIN_MESSAGE);
            if (username == null || username.trim().isEmpty()) {
                return; // cancelled or empty
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to reset password for user: " + username + "?", "Confirm Reset", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            var user = userService.getUserByUsername(username.trim());
            if (user == null) {
                JOptionPane.showMessageDialog(this, "User not found: " + username, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String tempPassword = generateSecureTemporaryPassword(12);
                boolean ok = userService.resetPasswordByAdmin(user.getUserId(), tempPassword, SessionManager.getInstance().getCurrentUser() != null ? SessionManager.getInstance().getCurrentUser().getUserId() : null);
                if (ok) {
                    // show the temporary password once to the admin
                    JOptionPane.showMessageDialog(this, "Password reset successfully. Temporary password:\n" + tempPassword + "\nPlease communicate it securely to the user. The user will be forced to change it on next login.");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to reset password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error resetting password: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    /**
     * Generates a secure temporary password with the given length using SecureRandom.
     */
    private String generateSecureTemporaryPassword(int length) {
        SecureRandom rnd = new SecureRandom();
        byte[] bytes = new byte[(int) Math.ceil(length * 6 / 8.0)]; // base64 yields ~6 bits/char
        rnd.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        if (token.length() > length) return token.substring(0, length);
        return token;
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
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton exportButton = new JButton("Export Report");
        exportButton.addActionListener(e -> exportReport());

    JButton changePwdButton = new JButton("Change Password");
    changePwdButton.addActionListener(e -> showChangePasswordDialog());

    JButton resetPwdButton = new JButton("Reset Password");
    resetPwdButton.addActionListener(e -> showResetPasswordDialog());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> mainWindow.logout());

        panel.add(exportButton);
    panel.add(changePwdButton);
    panel.add(resetPwdButton);
        panel.add(new JLabel(""));
        panel.add(logoutButton);

        return panel;
    }

    /**
     * Shows a dialog to change a user's password (admin action)
     */
    private void showChangePasswordDialog() {
        try {
            JPanel dialogPanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.gridx = 0;
            gbc.gridy = 0;

            dialogPanel.add(new JLabel("Username:"), gbc);
            gbc.gridx = 1;
            JTextField usernameField = new JTextField(15);
            dialogPanel.add(usernameField, gbc);

            gbc.gridx = 0;
            gbc.gridy++;
            dialogPanel.add(new JLabel("New Password:"), gbc);
            gbc.gridx = 1;
            JPasswordField newPassField = new JPasswordField(15);
            dialogPanel.add(newPassField, gbc);

            gbc.gridx = 0;
            gbc.gridy++;
            dialogPanel.add(new JLabel("Confirm Password:"), gbc);
            gbc.gridx = 1;
            JPasswordField confirmPassField = new JPasswordField(15);
            dialogPanel.add(confirmPassField, gbc);

            int result = JOptionPane.showConfirmDialog(this, dialogPanel, "Change User Password",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                String username = usernameField.getText().trim();
                String newPwd = new String(newPassField.getPassword()).trim();
                String confirmPwd = new String(confirmPassField.getPassword()).trim();

                if (username.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!newPwd.equals(confirmPwd)) {
                    JOptionPane.showMessageDialog(this, "Passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                var user = userService.getUserByUsername(username);
                if (user == null) {
                    JOptionPane.showMessageDialog(this, "User not found: " + username, "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                boolean ok = userService.updatePassword(user.getUserId(), newPwd);
                    if (ok) {
                        JOptionPane.showMessageDialog(this, "Password updated successfully for user: " + username);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to update password.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error changing password: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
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
        // Use a file filter for .txt files and ensure extension is added if user omits it
        javax.swing.filechooser.FileNameExtensionFilter filter = new javax.swing.filechooser.FileNameExtensionFilter(
                "Text Files", "txt");
        fileChooser.setFileFilter(filter);
        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                // Append .txt if user didn't provide it
                if (!file.getName().toLowerCase().endsWith(".txt")) {
                    file = new java.io.File(file.getParentFile(), file.getName() + ".txt");
                }
                try (java.io.FileWriter writer = new java.io.FileWriter(file)) {
                    writer.write(reportArea.getText());
                }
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
