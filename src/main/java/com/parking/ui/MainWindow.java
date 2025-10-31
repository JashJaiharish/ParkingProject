package com.parking.ui;

import com.parking.ui.screens.AdminDashboard;
import com.parking.ui.screens.AttendantDashboard;
import com.parking.ui.screens.LoginScreen;
import com.parking.util.Constants;
import com.parking.util.SessionManager;

import javax.swing.*;
import java.awt.*;

/**
 * MainWindow is the main application window and container for all screens
 */
public class MainWindow extends JFrame {
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private LoginScreen loginScreen;
    private AttendantDashboard attendantDashboard;
    private AdminDashboard adminDashboard;

    public MainWindow() {
        setupWindow();
        initializeScreens();
        showLoginScreen();
    }

    /**
     * Sets up the main window properties
     */
    private void setupWindow() {
        setTitle(Constants.APP_TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        setResizable(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Create card layout for screen switching
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        setContentPane(contentPanel);
    }

    /**
     * Initializes all screens
     */
    private void initializeScreens() {
        loginScreen = new LoginScreen(this);
        attendantDashboard = new AttendantDashboard(this);
        adminDashboard = new AdminDashboard(this);

        contentPanel.add(loginScreen, "LOGIN");
        contentPanel.add(attendantDashboard, "ATTENDANT");
        contentPanel.add(adminDashboard, "ADMIN");
    }

    /**
     * Shows login screen
     */
    public void showLoginScreen() {
        cardLayout.show(contentPanel, "LOGIN");
        setTitle(Constants.APP_TITLE);
    }

    /**
     * Shows attendant dashboard
     */
    public void showAttendantDashboard() {
        SessionManager session = SessionManager.getInstance();
        if (session.isAttendant()) {
            attendantDashboard.refresh();
            cardLayout.show(contentPanel, "ATTENDANT");
            setTitle(Constants.APP_TITLE + " - Attendant (" + session.getCurrentUsername() + ")");
        }
    }

    /**
     * Shows admin dashboard
     */
    public void showAdminDashboard() {
        SessionManager session = SessionManager.getInstance();
        if (session.isAdmin()) {
            adminDashboard.refresh();
            cardLayout.show(contentPanel, "ADMIN");
            setTitle(Constants.APP_TITLE + " - Administrator (" + session.getCurrentUsername() + ")");
        }
    }

    /**
     * Handles logout
     */
    public void logout() {
        SessionManager.getInstance().logout();
        showLoginScreen();
        JOptionPane.showMessageDialog(this, "Logged out successfully", "Logout", JOptionPane.INFORMATION_MESSAGE);
    }
}
