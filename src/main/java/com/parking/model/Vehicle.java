package com.parking.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Vehicle model represents a vehicle parked in the system
 */
public class Vehicle {
    private int vehicleId;
    private String vehicleNumber;  // License plate
    private String vehicleType;  // CAR or BIKE
    private int entrySlotId;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Integer durationMinutes;
    private Double parkingFee;
    private String status;  // PARKED, EXITED, LOST_TICKET_EXIT
    private boolean lostTicketPenaltyApplied;
    private LocalDateTime createdAt;

    // Constructors
    public Vehicle() {
    }

    public Vehicle(String vehicleNumber, String vehicleType, int entrySlotId, LocalDateTime entryTime) {
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
        this.entrySlotId = entrySlotId;
        this.entryTime = entryTime;
        this.status = "PARKED";
    }

    // Getters and Setters
    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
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

    public int getEntrySlotId() {
        return entrySlotId;
    }

    public void setEntrySlotId(int entrySlotId) {
        this.entrySlotId = entrySlotId;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Double getParkingFee() {
        return parkingFee;
    }

    public void setParkingFee(Double parkingFee) {
        this.parkingFee = parkingFee;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isLostTicketPenaltyApplied() {
        return lostTicketPenaltyApplied;
    }

    public void setLostTicketPenaltyApplied(boolean lostTicketPenaltyApplied) {
        this.lostTicketPenaltyApplied = lostTicketPenaltyApplied;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "vehicleId=" + vehicleId +
                ", vehicleNumber='" + vehicleNumber + '\'' +
                ", vehicleType='" + vehicleType + '\'' +
                ", entrySlotId=" + entrySlotId +
                ", entryTime=" + entryTime +
                ", exitTime=" + exitTime +
                ", durationMinutes=" + durationMinutes +
                ", parkingFee=" + parkingFee +
                ", status='" + status + '\'' +
                ", lostTicketPenaltyApplied=" + lostTicketPenaltyApplied +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vehicle vehicle = (Vehicle) o;
        return vehicleId == vehicle.vehicleId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId);
    }
}
