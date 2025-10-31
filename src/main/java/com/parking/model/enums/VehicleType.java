package com.parking.model.enums;

/**
 * VehicleType enum represents the types of vehicles that can be parked
 */
public enum VehicleType {
    CAR("CAR", "Car"),
    BIKE("BIKE", "Bike");

    private final String value;
    private final String displayName;

    VehicleType(String value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    public String getValue() {
        return value;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static VehicleType fromString(String value) {
        for (VehicleType type : VehicleType.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid vehicle type: " + value);
    }
}
