package com.parking.model;

import java.time.LocalDateTime;

/**
 * Reservation model represents a slot reservation
 */
public class Reservation {
    private int reservationId;
    private String vehicleNumber;
    private String vehicleType;  // CAR or BIKE
    private int slotId;
    private LocalDateTime reservedFrom;
    private LocalDateTime reservedUntil;
    private String status;  // ACTIVE, EXPIRED, USED
    private LocalDateTime createdAt;

    // Constructors
    public Reservation() {
    }

    public Reservation(String vehicleNumber, String vehicleType, int slotId,
                       LocalDateTime reservedFrom, LocalDateTime reservedUntil) {
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
        this.slotId = slotId;
        this.reservedFrom = reservedFrom;
        this.reservedUntil = reservedUntil;
        this.status = "ACTIVE";
    }

    // Getters and Setters
    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public int getSlotId() {
        return slotId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public LocalDateTime getReservedFrom() {
        return reservedFrom;
    }

    public void setReservedFrom(LocalDateTime reservedFrom) {
        this.reservedFrom = reservedFrom;
    }

    public LocalDateTime getReservedUntil() {
        return reservedUntil;
    }

    public void setReservedUntil(LocalDateTime reservedUntil) {
        this.reservedUntil = reservedUntil;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "reservationId=" + reservationId +
                ", vehicleNumber='" + vehicleNumber + '\'' +
                ", vehicleType='" + vehicleType + '\'' +
                ", slotId=" + slotId +
                ", reservedFrom=" + reservedFrom +
                ", reservedUntil=" + reservedUntil +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
