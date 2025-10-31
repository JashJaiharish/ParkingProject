package com.parking.model.enums;

/**
 * PaymentStatus enum represents the status of a payment transaction
 */
public enum PaymentStatus {
    PENDING("PENDING", "Pending"),
    COMPLETED("COMPLETED", "Completed"),
    FAILED("FAILED", "Failed");

    private final String value;
    private final String displayName;

    PaymentStatus(String value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    public String getValue() {
        return value;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static PaymentStatus fromString(String value) {
        for (PaymentStatus status : PaymentStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid payment status: " + value);
    }
}
