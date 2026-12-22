package com.parking.tools;

import com.parking.model.User;
import com.parking.service.UserService;

public class ResetPassword {
    public static void main(String[] args) {
        try {
            String username = args.length > 0 ? args[0] : "admin";
            String tempPassword = username.equals("admin") ? "Admin@123" : "Attendant@123";
            
            UserService userService = new UserService();
            User user = userService.getUserByUsername(username);
            if (user == null) {
                System.err.println("User '" + username + "' not found in database");
                return;
            }

            // Reset password
            boolean ok = userService.resetPasswordByAdmin(
                user.getUserId(), 
                tempPassword,
                null // no admin ID since this is a CLI tool
            );

            if (ok) {
                System.out.println("Successfully reset " + username + "'s password to: " + tempPassword);
                System.out.println("Please login and change this temporary password immediately.");
            } else {
                System.err.println("Failed to reset password for " + username);
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}