package com.parking.model;

import java.time.LocalDateTime;

/**
 * Ticket model represents a parking ticket issued for a vehicle
 */
public class Ticket {
    private int ticketId;
    private String ticketNumber;  // e.g., "TKT-20231215-00001"
    private int vehicleId;
    private LocalDateTime issuedAt;
    private boolean isLost;

    // Constructors
    public Ticket() {
    }

    public Ticket(String ticketNumber, int vehicleId, LocalDateTime issuedAt) {
        this.ticketNumber = ticketNumber;
        this.vehicleId = vehicleId;
        this.issuedAt = issuedAt;
        this.isLost = false;
    }

    // Getters and Setters
    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    public boolean isLost() {
        return isLost;
    }

    public void setLost(boolean lost) {
        isLost = lost;
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "ticketId=" + ticketId +
                ", ticketNumber='" + ticketNumber + '\'' +
                ", vehicleId=" + vehicleId +
                ", issuedAt=" + issuedAt +
                ", isLost=" + isLost +
                '}';
    }
}
