package com.parking.service;

import com.parking.exception.InvalidTicketException;
import com.parking.exception.SlotNotAvailableException;
import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.repository.TransactionRepository;
import com.parking.repository.VehicleRepository;
import com.parking.util.Constants;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * VehicleService handles vehicle entry and exit operations
 */
public class VehicleService {
    private final VehicleRepository vehicleRepository;
    private final SlotService slotService;
    private final PricingService pricingService;
    private final TicketService ticketService;
    private final TransactionRepository transactionRepository;

    public VehicleService() {
        this.vehicleRepository = new VehicleRepository();
        this.slotService = new SlotService();
        this.pricingService = new PricingService();
        this.ticketService = new TicketService();
        this.transactionRepository = new TransactionRepository();
    }

    /**
     * Processes vehicle entry
     * Returns the ticket number if successful
     * @param vehicleNumber Vehicle license plate/number
     * @param vehicleType Vehicle type (CAR or BIKE)
     * @return Ticket number if entry successful
     */
    public String processVehicleEntry(String vehicleNumber, String vehicleType)
            throws SQLException, SlotNotAvailableException {

        if (vehicleNumber == null || vehicleNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle number cannot be empty");
        }
        if (vehicleType == null || vehicleType.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle type cannot be empty");
        }

        // Check if vehicle is already parked
        Vehicle existingVehicle = vehicleRepository.findByVehicleNumber(vehicleNumber);
        if (existingVehicle != null && Constants.VEHICLE_STATUS_PARKED.equals(existingVehicle.getStatus())) {
            throw new IllegalArgumentException("Vehicle already parked: " + vehicleNumber);
        }

        // Find nearest available slot
        var slot = slotService.findAndAllocateNearestSlot(vehicleType);

        // Create vehicle record
        Vehicle vehicle = new Vehicle(vehicleNumber, vehicleType, slot.getSlotId(), LocalDateTime.now());
        int vehicleId = vehicleRepository.create(vehicle);

        if (vehicleId <= 0) {
            throw new SQLException("Failed to create vehicle record");
        }

        // Create ticket
        String ticketNumber = ticketService.createTicket(vehicleId);
        if (ticketNumber == null) {
            throw new SQLException("Failed to create ticket");
        }

        // Mark slot as occupied
        slotService.markSlotAsOccupied(slot.getSlotId(), vehicleId);

        return ticketNumber;
    }

    /**
     * Processes vehicle exit by ticket number
     * @param ticketNumber Parking ticket number
     * @return Vehicle data including fee information
     */
    public VehicleExitData processVehicleExit(String ticketNumber)
            throws SQLException, InvalidTicketException {

        if (ticketNumber == null || ticketNumber.trim().isEmpty()) {
            throw new InvalidTicketException("Ticket number cannot be empty");
        }

        // Find ticket
        Ticket ticket = ticketService.findByTicketNumber(ticketNumber);
        if (ticket == null) {
            throw new InvalidTicketException("Ticket not found");
        }

        // Get vehicle
        Vehicle vehicle = vehicleRepository.findById(ticket.getVehicleId());
        if (vehicle == null) {
            throw new InvalidTicketException("Vehicle not found for this ticket");
        }

        // Calculate fee
        LocalDateTime exitTime = LocalDateTime.now();
        double parkingFee = pricingService.calculateParkingFee(
            vehicle.getEntryTime(),
            exitTime,
            vehicle.getVehicleType()
        );
        int durationMinutes = pricingService.calculateDurationMinutes(
            vehicle.getEntryTime(),
            exitTime
        );

        // Update vehicle record
        vehicle.setExitTime(exitTime);
        vehicle.setDurationMinutes(durationMinutes);
        vehicle.setParkingFee(parkingFee);
        vehicle.setStatus(Constants.VEHICLE_STATUS_EXITED);
        vehicleRepository.update(vehicle);

        // Mark slot as available
        slotService.markSlotAsAvailable(vehicle.getEntrySlotId());

        // Record transaction
        transactionRepository.create(
            new com.parking.model.Transaction(
                vehicle.getVehicleId(),
                Constants.TRANSACTION_TYPE_PARKING_FEE,
                parkingFee,
                Constants.PAYMENT_STATUS_COMPLETED
            )
        );

        return new VehicleExitData(vehicle, parkingFee, false);
    }

    /**
     * Processes vehicle exit by vehicle number (lost ticket scenario)
     * @param vehicleNumber Vehicle number/license plate
     * @return Vehicle data including fee with lost ticket penalty
     */
    public VehicleExitData processVehicleExitByNumber(String vehicleNumber)
            throws SQLException, InvalidTicketException {

        if (vehicleNumber == null || vehicleNumber.trim().isEmpty()) {
            throw new InvalidTicketException("Vehicle number cannot be empty");
        }

        // Find parked vehicle
        Vehicle vehicle = vehicleRepository.findByVehicleNumber(vehicleNumber);
        if (vehicle == null) {
            throw new InvalidTicketException("No parked vehicle found for this number");
        }

        // Calculate fee
        LocalDateTime exitTime = LocalDateTime.now();
        double parkingFee = pricingService.calculateParkingFee(
            vehicle.getEntryTime(),
            exitTime,
            vehicle.getVehicleType()
        );
        int durationMinutes = pricingService.calculateDurationMinutes(
            vehicle.getEntryTime(),
            exitTime
        );

        // Update vehicle record with lost ticket status
        vehicle.setExitTime(exitTime);
        vehicle.setDurationMinutes(durationMinutes);
        vehicle.setParkingFee(parkingFee);
        vehicle.setStatus(Constants.VEHICLE_STATUS_LOST_TICKET_EXIT);
        vehicle.setLostTicketPenaltyApplied(true);
        vehicleRepository.update(vehicle);

        // Mark slot as available
        slotService.markSlotAsAvailable(vehicle.getEntrySlotId());

        // Record both transactions: parking fee and penalty
        transactionRepository.create(
            new com.parking.model.Transaction(
                vehicle.getVehicleId(),
                Constants.TRANSACTION_TYPE_PARKING_FEE,
                parkingFee,
                Constants.PAYMENT_STATUS_COMPLETED
            )
        );

        transactionRepository.create(
            new com.parking.model.Transaction(
                vehicle.getVehicleId(),
                Constants.TRANSACTION_TYPE_LOST_TICKET_PENALTY,
                Constants.LOST_TICKET_PENALTY,
                Constants.PAYMENT_STATUS_COMPLETED
            )
        );

        return new VehicleExitData(vehicle, parkingFee, true);
    }

    /**
     * Gets all parked vehicles
     */
    public List<Vehicle> getAllParkedVehicles() throws SQLException {
        return vehicleRepository.findAllParked();
    }

    /**
     * Gets vehicles that exited on a given date
     */
    public List<Vehicle> getVehiclesExitedOnDate(LocalDateTime date) throws SQLException {
        return vehicleRepository.findExitedOnDate(date);
    }

    /**
     * Data class for vehicle exit information
     */
    public static class VehicleExitData {
        public Vehicle vehicle;
        public double parkingFee;
        public boolean lostTicketPenalty;

        public VehicleExitData(Vehicle vehicle, double parkingFee, boolean lostTicketPenalty) {
            this.vehicle = vehicle;
            this.parkingFee = parkingFee;
            this.lostTicketPenalty = lostTicketPenalty;
        }

        public double getTotalAmount() {
            double total = parkingFee;
            if (lostTicketPenalty) {
                total += Constants.LOST_TICKET_PENALTY;
            }
            return total;
        }
    }
}
