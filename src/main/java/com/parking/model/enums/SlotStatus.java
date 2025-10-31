package com.parking.model.enums;

/**
 * SlotStatus enum represents the status of a parking slot
 */
public enum SlotStatus {
    AVAILABLE("AVAILABLE", "🟢 Available"),
    OCCUPIED("OCCUPIED", "🔴 Occupied"),
    RESERVED("RESERVED", "🟡 Reserved");

    private final String value;
    private final String displayName;

    SlotStatus(String value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    public String getValue() {
        return value;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static SlotStatus fromString(String value) {
        for (SlotStatus status : SlotStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid slot status: " + value);
    }
}
