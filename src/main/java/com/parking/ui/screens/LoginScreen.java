package com.parking.ui.screens;

import com.parking.exception.AuthenticationException;
import com.parking.service.UserService;
import com.parking.ui.MainWindow;
import com.parking.util.Constants;
import com.parking.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * LoginScreen provides user authentication interface
 */
public class LoginScreen extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel errorLabel;
    private UserService userService;
    private MainWindow mainWindow;

    public LoginScreen(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.userService = new UserService();
        initializeUI();
    }

    /**
     * Initializes the login screen UI
     */
    private void initializeUI() {
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 240, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Title
        JLabel titleLabel = new JLabel(Constants.APP_TITLE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        // Username label and field
        gbc.gridwidth = 1;
        gbc.gridy++;
        JLabel usernameLabel = new JLabel("Username:");
        add(usernameLabel, gbc);

        gbc.gridx = 1;
        usernameField = new JTextField(20);
        add(usernameField, gbc);

        // Password label and field
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel passwordLabel = new JLabel("Password:");
        add(passwordLabel, gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        add(passwordField, gbc);

        // Error label
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        errorLabel = new JLabel(" ");
        errorLabel.setForeground(Color.RED);
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        add(errorLabel, gbc);

        // Login button
        gbc.gridy++;
        loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(100, 30));
        loginButton.addActionListener(e -> performLogin());
        add(loginButton, gbc);

        // Set focus to username field
        usernameField.requestFocus();
    }

    /**
     * Performs login authentication
     */
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password");
            return;
        }

        try {
            var user = userService.authenticate(username, password);

            // Store user in session
            SessionManager.getInstance().setCurrentUser(user);

            // Clear fields
            usernameField.setText("");
            passwordField.setText("");
            errorLabel.setText(" ");

            // Navigate to appropriate dashboard
            if ("ADMIN".equals(user.getRole())) {
                mainWindow.showAdminDashboard();
            } else if ("ATTENDANT".equals(user.getRole())) {
                mainWindow.showAttendantDashboard();
            }

        } catch (AuthenticationException ex) {
            errorLabel.setText("Invalid credentials");
            passwordField.setText("");
        } catch (Exception ex) {
            errorLabel.setText("System error. Please try again.");
            ex.printStackTrace();
        }
    }
}
