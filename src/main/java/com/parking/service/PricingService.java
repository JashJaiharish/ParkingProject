package com.parking.service;

import com.parking.model.Pricing;
import com.parking.repository.PricingRepository;
import com.parking.util.Constants;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * PricingService handles parking fee calculations
 */
public class PricingService {
    private final PricingRepository pricingRepository;

    public PricingService() {
        this.pricingRepository = new PricingRepository();
    }

    /**
     * Calculates parking fee based on entry time, exit time, and vehicle type
     * Fee is rounded up to nearest 50 paise
     * @param entryTime Vehicle entry time
     * @param exitTime Vehicle exit time
     * @param vehicleType Vehicle type (CAR or BIKE)
     * @return Calculated parking fee
     */
    public double calculateParkingFee(LocalDateTime entryTime, LocalDateTime exitTime, String vehicleType) throws SQLException {
        if (entryTime == null || exitTime == null) {
            throw new IllegalArgumentException("Entry and exit times cannot be null");
        }
        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException("Exit time must be after entry time");
        }

        // Calculate duration in minutes
        long durationMinutes = ChronoUnit.MINUTES.between(entryTime, exitTime);
        if (durationMinutes == 0) {
            durationMinutes = 1;  // Minimum 1 minute
        }

        // Get hourly rate for vehicle type
        Pricing pricing = pricingRepository.findByVehicleType(vehicleType);
        if (pricing == null) {
            throw new IllegalArgumentException("No pricing configured for vehicle type: " + vehicleType);
        }

        double hourlyRate = pricing.getHourlyRate();

        // Calculate fee: (duration in minutes / 60) * hourly rate
        double fee = (durationMinutes / 60.0) * hourlyRate;

        // Apply minimum charges based on vehicle type
        if (vehicleType.equals("CAR")) {
            fee = Math.max(fee, Constants.CAR_MINIMUM_CHARGE);
        } else if (vehicleType.equals("BIKE")) {
            fee = Math.max(fee, Constants.BIKE_MINIMUM_CHARGE);
        }

        // Round up to nearest 50 paise (0.50)
        fee = roundToNearest(fee, Constants.FEE_ROUNDING_PRECISION);

        return fee;
    }

    /**
     * Calculates total fee including lost ticket penalty
     * @param parkingFee Base parking fee
     * @param applyLostTicketPenalty Whether to apply lost ticket penalty
     * @return Total fee including penalty if applicable
     */
    public double calculateTotalFee(double parkingFee, boolean applyLostTicketPenalty) {
        double total = parkingFee;
        if (applyLostTicketPenalty) {
            total += Constants.LOST_TICKET_PENALTY;
        }
        return total;
    }

    /**
     * Calculates duration in minutes between two times
     */
    public int calculateDurationMinutes(LocalDateTime entryTime, LocalDateTime exitTime) {
        if (entryTime == null || exitTime == null) {
            return 0;
        }
        return (int) ChronoUnit.MINUTES.between(entryTime, exitTime);
    }

    /**
     * Gets hourly rate for a vehicle type
     */
    public double getHourlyRate(String vehicleType) throws SQLException {
        Pricing pricing = pricingRepository.findByVehicleType(vehicleType);
        if (pricing == null) {
            throw new IllegalArgumentException("No pricing configured for vehicle type: " + vehicleType);
        }
        return pricing.getHourlyRate();
    }

    /**
     * Updates pricing for a vehicle type
     */
    public boolean updatePricing(String vehicleType, double hourlyRate) throws SQLException {
        Pricing pricing = pricingRepository.findByVehicleType(vehicleType);
        if (pricing == null) {
            return false;
        }
        pricing.setHourlyRate(hourlyRate);
        return pricingRepository.update(pricing);
    }

    /**
     * Rounds a number to nearest precision value
     * E.g., roundToNearest(50.25, 0.50) = 50.50
     */
    private double roundToNearest(double value, double precision) {
        if (precision == 0) {
            return value;
        }
        return Math.ceil(value / precision) * precision;
    }
}
