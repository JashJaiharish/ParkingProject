package com.parking.model.enums;

/**
 * VehicleStatus enum represents the status of a vehicle in the system
 */
public enum VehicleStatus {
    PARKED("PARKED", "Currently Parked"),
    EXITED("EXITED", "Exited"),
    LOST_TICKET_EXIT("LOST_TICKET_EXIT", "Exited (Lost Ticket)");

    private final String value;
    private final String displayName;

    VehicleStatus(String value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    public String getValue() {
        return value;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static VehicleStatus fromString(String value) {
        for (VehicleStatus status : VehicleStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid vehicle status: " + value);
    }
}
