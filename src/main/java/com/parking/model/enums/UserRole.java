package com.parking.model.enums;

/**
 * UserRole enum represents the roles/permissions in the system
 */
public enum UserRole {
    ADMIN("ADMIN", "Administrator"),
    ATTENDANT("ATTENDANT", "Parking Attendant");

    private final String value;
    private final String displayName;

    UserRole(String value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    public String getValue() {
        return value;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static UserRole fromString(String value) {
        for (UserRole role : UserRole.values()) {
            if (role.value.equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Invalid user role: " + value);
    }
}
