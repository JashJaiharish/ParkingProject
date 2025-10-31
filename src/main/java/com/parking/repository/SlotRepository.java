package com.parking.repository;

import com.parking.model.ParkingSlot;
import com.parking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SlotRepository handles database operations for ParkingSlot entity
 */
public class SlotRepository {
    private final DatabaseConnection dbConnection;

    public SlotRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Finds a slot by ID
     */
    public ParkingSlot findById(int slotId) throws SQLException {
        String sql = "SELECT * FROM parking_slots WHERE slot_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, slotId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToSlot(rs);
            }
        }
        return null;
    }

    /**
     * Finds a slot by slot number
     */
    public ParkingSlot findBySlotNumber(String slotNumber) throws SQLException {
        String sql = "SELECT * FROM parking_slots WHERE slot_number = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, slotNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToSlot(rs);
            }
        }
        return null;
    }

    /**
     * Finds all available slots in a zone
     */
    public List<ParkingSlot> findAvailableSlotsByZone(String zone) throws SQLException {
        List<ParkingSlot> slots = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots WHERE zone = ? AND status = 'AVAILABLE' ORDER BY slot_number ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, zone);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                slots.add(mapResultSetToSlot(rs));
            }
        }
        return slots;
    }

    /**
     * Finds all slots in a zone
     */
    public List<ParkingSlot> findAllByZone(String zone) throws SQLException {
        List<ParkingSlot> slots = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots WHERE zone = ? ORDER BY slot_number ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, zone);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                slots.add(mapResultSetToSlot(rs));
            }
        }
        return slots;
    }

    /**
     * Finds all slots
     */
    public List<ParkingSlot> findAll() throws SQLException {
        List<ParkingSlot> slots = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots ORDER BY zone, slot_number ASC";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                slots.add(mapResultSetToSlot(rs));
            }
        }
        return slots;
    }

    /**
     * Gets count of available slots by zone
     */
    public int countAvailableByZone(String zone) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM parking_slots WHERE zone = ? AND status = 'AVAILABLE'";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, zone);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count");
            }
        }
        return 0;
    }

    /**
     * Gets count of occupied slots by zone
     */
    public int countOccupiedByZone(String zone) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM parking_slots WHERE zone = ? AND status = 'OCCUPIED'";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, zone);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count");
            }
        }
        return 0;
    }

    /**
     * Updates a slot
     */
    public boolean update(ParkingSlot slot) throws SQLException {
        String sql = "UPDATE parking_slots SET slot_number = ?, zone = ?, status = ?, " +
                     "current_vehicle_id = ?, reserved_by_vehicle_id = ? WHERE slot_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, slot.getSlotNumber());
            stmt.setString(2, slot.getZone());
            stmt.setString(3, slot.getStatus());
            stmt.setObject(4, slot.getCurrentVehicleId());
            stmt.setObject(5, slot.getReservedByVehicleId());
            stmt.setInt(6, slot.getSlotId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Maps a ResultSet row to a ParkingSlot object
     */
    private ParkingSlot mapResultSetToSlot(ResultSet rs) throws SQLException {
        ParkingSlot slot = new ParkingSlot();
        slot.setSlotId(rs.getInt("slot_id"));
        slot.setSlotNumber(rs.getString("slot_number"));
        slot.setZone(rs.getString("zone"));
        slot.setStatus(rs.getString("status"));
        slot.setCurrentVehicleId((Integer) rs.getObject("current_vehicle_id"));
        slot.setReservedByVehicleId((Integer) rs.getObject("reserved_by_vehicle_id"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            slot.setCreatedAt(createdAt.toLocalDateTime());
        }

        return slot;
    }
}
