package com.parking.model;

import java.time.LocalDateTime;

/**
 * ParkingSlot model represents a single parking slot
 */
public class ParkingSlot {
    private int slotId;
    private String slotNumber;  // e.g., "C1", "B5"
    private String zone;  // CAR_ZONE or BIKE_ZONE
    private String status;  // AVAILABLE, OCCUPIED, RESERVED
    private Integer currentVehicleId;  // NULL if not occupied
    private Integer reservedByVehicleId;  // NULL if not reserved
    private LocalDateTime createdAt;

    // Constructors
    public ParkingSlot() {
    }

    public ParkingSlot(int slotId, String slotNumber, String zone, String status) {
        this.slotId = slotId;
        this.slotNumber = slotNumber;
        this.zone = zone;
        this.status = status;
    }

    public ParkingSlot(String slotNumber, String zone, String status) {
        this.slotNumber = slotNumber;
        this.zone = zone;
        this.status = status;
    }

    // Getters and Setters
    public int getSlotId() {
        return slotId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getCurrentVehicleId() {
        return currentVehicleId;
    }

    public void setCurrentVehicleId(Integer currentVehicleId) {
        this.currentVehicleId = currentVehicleId;
    }

    public Integer getReservedByVehicleId() {
        return reservedByVehicleId;
    }

    public void setReservedByVehicleId(Integer reservedByVehicleId) {
        this.reservedByVehicleId = reservedByVehicleId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ParkingSlot{" +
                "slotId=" + slotId +
                ", slotNumber='" + slotNumber + '\'' +
                ", zone='" + zone + '\'' +
                ", status='" + status + '\'' +
                ", currentVehicleId=" + currentVehicleId +
                ", createdAt=" + createdAt +
                '}';
    }
}
