package com.parking.model;

import java.time.LocalDateTime;

/**
 * Pricing model represents pricing rules for vehicle types
 */
public class Pricing {
    private int pricingId;
    private String vehicleType;  // CAR or BIKE
    private double hourlyRate;
    private LocalDateTime updatedAt;

    // Constructors
    public Pricing() {
    }

    public Pricing(String vehicleType, double hourlyRate) {
        this.vehicleType = vehicleType;
        this.hourlyRate = hourlyRate;
    }

    // Getters and Setters
    public int getPricingId() {
        return pricingId;
    }

    public void setPricingId(int pricingId) {
        this.pricingId = pricingId;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Pricing{" +
                "pricingId=" + pricingId +
                ", vehicleType='" + vehicleType + '\'' +
                ", hourlyRate=" + hourlyRate +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
