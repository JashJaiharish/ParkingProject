package com.parking.service;

import com.parking.model.Vehicle;
import com.parking.repository.TransactionRepository;
import com.parking.repository.VehicleRepository;
import com.parking.util.Constants;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ReportingService provides analytics and reporting functionality
 */
public class ReportingService {
    private final VehicleRepository vehicleRepository;
    private final TransactionRepository transactionRepository;
    private final SlotService slotService;

    public ReportingService() {
        this.vehicleRepository = new VehicleRepository();
        this.transactionRepository = new TransactionRepository();
        this.slotService = new SlotService();
    }

    /**
     * Gets total daily earnings for a specific date
     */
    public double getTotalDailyEarnings(LocalDateTime date) throws SQLException {
        return transactionRepository.getTotalByDate(date);
    }

    /**
     * Gets number of vehicles that exited on a specific date
     */
    public int getVehiclesParkedCount(LocalDateTime date) throws SQLException {
        List<Vehicle> vehicles = vehicleRepository.findExitedOnDate(date);
        return vehicles.size();
    }

    /**
     * Gets average parking duration for vehicles that exited on a specific date
     * Returns duration in minutes
     */
    public double getAverageParkingDuration(LocalDateTime date) throws SQLException {
        List<Vehicle> vehicles = vehicleRepository.findExitedOnDate(date);

        if (vehicles.isEmpty()) {
            return 0.0;
        }

        long totalMinutes = 0;
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getDurationMinutes() != null) {
                totalMinutes += vehicle.getDurationMinutes();
            }
        }

        return (double) totalMinutes / vehicles.size();
    }

    /**
     * Gets slot usage rate for a specific zone on a date
     * Returns percentage (0-100)
     */
    public double getSlotUsageRate(String zone, LocalDateTime date) throws SQLException {
        List<Vehicle> vehiclesExited = vehicleRepository.findExitedOnDate(date);

        // Count vehicles for this zone
        int zoneVehicles = 0;
        for (Vehicle vehicle : vehiclesExited) {
            String vehicleZone = slotService.getZoneForVehicleType(vehicle.getVehicleType());
            if (zone.equals(vehicleZone)) {
                zoneVehicles++;
            }
        }

        int totalSlots = slotService.getTotalSlots(zone);
        if (totalSlots == 0) {
            return 0.0;
        }

        return (double) zoneVehicles / totalSlots * 100;
    }

    /**
     * Gets daily report for a specific date
     */
    public DailyReport getDailyReport(LocalDateTime date) throws SQLException {
        double totalEarnings = getTotalDailyEarnings(date);
        int vehiclesParked = getVehiclesParkedCount(date);
        double avgDuration = getAverageParkingDuration(date);
        double carUsageRate = getSlotUsageRate(Constants.ZONE_CAR, date);
        double bikeUsageRate = getSlotUsageRate(Constants.ZONE_BIKE, date);

        return new DailyReport(date, totalEarnings, vehiclesParked, avgDuration, carUsageRate, bikeUsageRate);
    }

    /**
     * Gets reports for last N days
     */
    public List<DailyReport> getReportsForLastNDays(int days) throws SQLException {
        List<DailyReport> reports = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 0; i < days; i++) {
            LocalDateTime date = now.minusDays(i);
            DailyReport report = getDailyReport(date);
            reports.add(report);
        }

        return reports;
    }

    /**
     * Gets vehicle distribution (cars vs bikes) for a date
     */
    public VehicleDistribution getVehicleDistribution(LocalDateTime date) throws SQLException {
        List<Vehicle> vehicles = vehicleRepository.findExitedOnDate(date);

        int carCount = 0;
        int bikeCount = 0;

        for (Vehicle vehicle : vehicles) {
            if (Constants.VEHICLE_TYPE_CAR.equals(vehicle.getVehicleType())) {
                carCount++;
            } else if (Constants.VEHICLE_TYPE_BIKE.equals(vehicle.getVehicleType())) {
                bikeCount++;
            }
        }

        return new VehicleDistribution(carCount, bikeCount);
    }

    /**
     * Data class for daily report
     */
    public static class DailyReport {
        public LocalDateTime date;
        public double totalEarnings;
        public int vehiclesParked;
        public double avgParkingDuration;
        public double carUsageRate;
        public double bikeUsageRate;

        public DailyReport(LocalDateTime date, double totalEarnings, int vehiclesParked,
                          double avgParkingDuration, double carUsageRate, double bikeUsageRate) {
            this.date = date;
            this.totalEarnings = totalEarnings;
            this.vehiclesParked = vehiclesParked;
            this.avgParkingDuration = avgParkingDuration;
            this.carUsageRate = carUsageRate;
            this.bikeUsageRate = bikeUsageRate;
        }
    }

    /**
     * Data class for vehicle distribution
     */
    public static class VehicleDistribution {
        public int carCount;
        public int bikeCount;

        public VehicleDistribution(int carCount, int bikeCount) {
            this.carCount = carCount;
            this.bikeCount = bikeCount;
        }

        public int getTotalVehicles() {
            return carCount + bikeCount;
        }

        public double getCarPercentage() {
            int total = getTotalVehicles();
            if (total == 0) return 0;
            return (double) carCount / total * 100;
        }

        public double getBikePercentage() {
            int total = getTotalVehicles();
            if (total == 0) return 0;
            return (double) bikeCount / total * 100;
        }
    }
}
