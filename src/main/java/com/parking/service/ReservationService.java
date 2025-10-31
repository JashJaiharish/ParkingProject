package com.parking.service;

import com.parking.model.ParkingSlot;
import com.parking.model.Reservation;
import com.parking.repository.ReservationRepository;
import com.parking.util.Constants;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ReservationService handles parking slot reservations
 */
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final SlotService slotService;

    public ReservationService() {
        this.reservationRepository = new ReservationRepository();
        this.slotService = new SlotService();
    }

    /**
     * Creates a reservation for a vehicle
     * @param vehicleNumber Vehicle license plate
     * @param vehicleType Vehicle type (CAR or BIKE)
     * @param slotId Parking slot ID
     * @param reservedFrom Reservation start time
     * @param reservedUntil Reservation end time
     * @return Reservation ID if successful, -1 otherwise
     */
    public int createReservation(String vehicleNumber, String vehicleType, int slotId,
                                 LocalDateTime reservedFrom, LocalDateTime reservedUntil)
            throws SQLException {

        if (vehicleNumber == null || vehicleNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle number cannot be empty");
        }
        if (vehicleType == null || vehicleType.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle type cannot be empty");
        }
        if (reservedFrom == null || reservedUntil == null) {
            throw new IllegalArgumentException("Reservation times cannot be null");
        }
        if (reservedUntil.isBefore(reservedFrom)) {
            throw new IllegalArgumentException("Reservation end time must be after start time");
        }

        Reservation reservation = new Reservation(vehicleNumber, vehicleType, slotId, reservedFrom, reservedUntil);
        int reservationId = reservationRepository.create(reservation);

        if (reservationId > 0) {
            // Mark slot as reserved
            slotService.markSlotAsReserved(slotId);
        }

        return reservationId;
    }

    /**
     * Cancels a reservation
     * @param reservationId Reservation ID
     * @return true if successful, false otherwise
     */
    public boolean cancelReservation(int reservationId) throws SQLException {
        Reservation reservation = reservationRepository.findById(reservationId);
        if (reservation == null) {
            return false;
        }

        // Mark slot as available
        slotService.markSlotAsAvailable(reservation.getSlotId());

        // Delete reservation
        return reservationRepository.delete(reservationId);
    }

    /**
     * Checks and expires reservations that have passed their end time
     * Should be called periodically (every 5 minutes)
     */
    public void expireReservations() throws SQLException {
        List<Reservation> expiredReservations = reservationRepository.findExpiredReservations();

        for (Reservation reservation : expiredReservations) {
            reservation.setStatus(Constants.RESERVATION_STATUS_EXPIRED);
            reservationRepository.update(reservation);
            slotService.markSlotAsAvailable(reservation.getSlotId());
        }
    }

    /**
     * Finds available slots for a time window
     * @param vehicleType Vehicle type (CAR or BIKE)
     * @param from Reservation start time
     * @param until Reservation end time
     * @return List of available slots
     */
    public List<ParkingSlot> findAvailableSlots(String vehicleType, LocalDateTime from, LocalDateTime until)
            throws SQLException {

        String zone = slotService.getZoneForVehicleType(vehicleType);
        List<ParkingSlot> slots = slotService.getAllSlotsByZone(zone);

        // Filter out slots with conflicting reservations
        List<ParkingSlot> availableSlots = new java.util.ArrayList<>();
        for (ParkingSlot slot : slots) {
            if (Constants.STATUS_AVAILABLE.equals(slot.getStatus())) {
                List<Reservation> slotReservations = reservationRepository.findBySlotId(slot.getSlotId());

                boolean hasConflict = false;
                for (Reservation res : slotReservations) {
                    if (Constants.RESERVATION_STATUS_ACTIVE.equals(res.getStatus())) {
                        // Check for time overlap
                        if (!(until.isBefore(res.getReservedFrom()) || from.isAfter(res.getReservedUntil()))) {
                            hasConflict = true;
                            break;
                        }
                    }
                }

                if (!hasConflict) {
                    availableSlots.add(slot);
                }
            }
        }

        return availableSlots;
    }

    /**
     * Gets a reservation by ID
     */
    public Reservation getReservation(int reservationId) throws SQLException {
        return reservationRepository.findById(reservationId);
    }

    /**
     * Gets all active reservations
     */
    public List<Reservation> getAllActiveReservations() throws SQLException {
        return reservationRepository.findAllActive();
    }

    /**
     * Gets reservations for a vehicle number
     */
    public List<Reservation> getReservationsByVehicleNumber(String vehicleNumber) throws SQLException {
        return reservationRepository.findByVehicleNumber(vehicleNumber);
    }

    /**
     * Marks a reservation as used
     */
    public boolean markReservationAsUsed(int reservationId) throws SQLException {
        Reservation reservation = reservationRepository.findById(reservationId);
        if (reservation == null) {
            return false;
        }
        reservation.setStatus(Constants.RESERVATION_STATUS_USED);
        return reservationRepository.update(reservation);
    }

    /**
     * Gets reservation status by slot ID and time window
     */
    public Reservation findReservationForSlotAtTime(int slotId, LocalDateTime checkTime) throws SQLException {
        List<Reservation> reservations = reservationRepository.findBySlotId(slotId);

        for (Reservation res : reservations) {
            if (Constants.RESERVATION_STATUS_ACTIVE.equals(res.getStatus())) {
                if (!checkTime.isBefore(res.getReservedFrom()) && !checkTime.isAfter(res.getReservedUntil())) {
                    return res;
                }
            }
        }

        return null;
    }
}
