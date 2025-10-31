package com.parking.service;

import com.parking.exception.SlotNotAvailableException;
import com.parking.model.ParkingSlot;
import com.parking.repository.SlotRepository;
import com.parking.util.Constants;

import java.sql.SQLException;
import java.util.List;

/**
 * SlotService handles parking slot management and allocation
 */
public class SlotService {
    private final SlotRepository slotRepository;

    public SlotService() {
        this.slotRepository = new SlotRepository();
    }

    /**
     * Gets the zone for a vehicle type
     */
    public String getZoneForVehicleType(String vehicleType) {
        if (Constants.VEHICLE_TYPE_CAR.equals(vehicleType)) {
            return Constants.ZONE_CAR;
        } else if (Constants.VEHICLE_TYPE_BIKE.equals(vehicleType)) {
            return Constants.ZONE_BIKE;
        }
        throw new IllegalArgumentException("Invalid vehicle type: " + vehicleType);
    }

    /**
     * Finds and returns the nearest available slot for a vehicle type
     * Nearest means lowest slot number in order
     * @param vehicleType Vehicle type (CAR or BIKE)
     * @return Available slot, or throws exception if none available
     */
    public ParkingSlot findAndAllocateNearestSlot(String vehicleType) throws SQLException, SlotNotAvailableException {
        String zone = getZoneForVehicleType(vehicleType);
        List<ParkingSlot> availableSlots = slotRepository.findAvailableSlotsByZone(zone);

        if (availableSlots.isEmpty()) {
            throw new SlotNotAvailableException("No available slots for " + vehicleType + " zone");
        }

        // First available slot (already ordered by slot_number ASC)
        ParkingSlot slot = availableSlots.get(0);
        return slot;
    }

    /**
     * Marks a slot as occupied with a vehicle
     * @param slotId Slot ID
     * @param vehicleId Vehicle ID
     */
    public boolean markSlotAsOccupied(int slotId, int vehicleId) throws SQLException {
        ParkingSlot slot = slotRepository.findById(slotId);
        if (slot == null) {
            return false;
        }
        slot.setStatus(Constants.STATUS_OCCUPIED);
        slot.setCurrentVehicleId(vehicleId);
        return slotRepository.update(slot);
    }

    /**
     * Marks a slot as available
     * @param slotId Slot ID
     */
    public boolean markSlotAsAvailable(int slotId) throws SQLException {
        ParkingSlot slot = slotRepository.findById(slotId);
        if (slot == null) {
            return false;
        }
        slot.setStatus(Constants.STATUS_AVAILABLE);
        slot.setCurrentVehicleId(null);
        return slotRepository.update(slot);
    }

    /**
     * Marks a slot as reserved
     * @param slotId Slot ID
     */
    public boolean markSlotAsReserved(int slotId) throws SQLException {
        ParkingSlot slot = slotRepository.findById(slotId);
        if (slot == null) {
            return false;
        }
        slot.setStatus(Constants.STATUS_RESERVED);
        return slotRepository.update(slot);
    }

    /**
     * Gets all available slots in a zone
     */
    public List<ParkingSlot> getAvailableSlotsByZone(String zone) throws SQLException {
        return slotRepository.findAvailableSlotsByZone(zone);
    }

    /**
     * Gets all slots in a zone
     */
    public List<ParkingSlot> getAllSlotsByZone(String zone) throws SQLException {
        return slotRepository.findAllByZone(zone);
    }

    /**
     * Gets all slots
     */
    public List<ParkingSlot> getAllSlots() throws SQLException {
        return slotRepository.findAll();
    }

    /**
     * Gets a slot by ID
     */
    public ParkingSlot getSlotById(int slotId) throws SQLException {
        return slotRepository.findById(slotId);
    }

    /**
     * Gets a slot by slot number
     */
    public ParkingSlot getSlotByNumber(String slotNumber) throws SQLException {
        return slotRepository.findBySlotNumber(slotNumber);
    }

    /**
     * Counts available slots in a zone
     */
    public int countAvailableSlots(String zone) throws SQLException {
        return slotRepository.countAvailableByZone(zone);
    }

    /**
     * Counts occupied slots in a zone
     */
    public int countOccupiedSlots(String zone) throws SQLException {
        return slotRepository.countOccupiedByZone(zone);
    }

    /**
     * Gets total slots for a zone
     */
    public int getTotalSlots(String zone) {
        if (Constants.ZONE_CAR.equals(zone)) {
            return Constants.CAR_ZONE_TOTAL_SLOTS;
        } else if (Constants.ZONE_BIKE.equals(zone)) {
            return Constants.BIKE_ZONE_TOTAL_SLOTS;
        }
        throw new IllegalArgumentException("Invalid zone: " + zone);
    }

    /**
     * Gets availability percentage for a zone
     */
    public double getAvailabilityPercentage(String zone) throws SQLException {
        int available = countAvailableSlots(zone);
        int total = getTotalSlots(zone);
        return (double) available / total * 100;
    }
}
