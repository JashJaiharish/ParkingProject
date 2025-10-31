package com.parking.repository;

import com.parking.model.Vehicle;
import com.parking.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * VehicleRepository handles database operations for Vehicle entity
 */
public class VehicleRepository {
    private final DatabaseConnection dbConnection;

    public VehicleRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Finds a vehicle by ID
     */
    public Vehicle findById(int vehicleId) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE vehicle_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vehicleId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToVehicle(rs);
            }
        }
        return null;
    }

    /**
     * Finds a vehicle by vehicle number
     */
    public Vehicle findByVehicleNumber(String vehicleNumber) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE vehicle_number = ? AND status = 'PARKED'";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, vehicleNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToVehicle(rs);
            }
        }
        return null;
    }

    /**
     * Finds all parked vehicles
     */
    public List<Vehicle> findAllParked() throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE status = 'PARKED'";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
        }
        return vehicles;
    }

    /**
     * Finds all vehicles exited on a given date
     */
    public List<Vehicle> findExitedOnDate(LocalDateTime date) throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE DATE(exit_time) = DATE(?) AND status IN ('EXITED', 'LOST_TICKET_EXIT')";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(date));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
        }
        return vehicles;
    }

    /**
     * Creates a new vehicle record
     */
    public int create(Vehicle vehicle) throws SQLException {
        String sql = "INSERT INTO vehicles (vehicle_number, vehicle_type, entry_slot_id, entry_time, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, vehicle.getVehicleNumber());
            stmt.setString(2, vehicle.getVehicleType());
            stmt.setInt(3, vehicle.getEntrySlotId());
            stmt.setTimestamp(4, Timestamp.valueOf(vehicle.getEntryTime()));
            stmt.setString(5, vehicle.getStatus());

            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Updates a vehicle record
     */
    public boolean update(Vehicle vehicle) throws SQLException {
        String sql = "UPDATE vehicles SET vehicle_number = ?, vehicle_type = ?, entry_slot_id = ?, " +
                     "entry_time = ?, exit_time = ?, duration_minutes = ?, parking_fee = ?, " +
                     "status = ?, lost_ticket_penalty_applied = ? WHERE vehicle_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, vehicle.getVehicleNumber());
            stmt.setString(2, vehicle.getVehicleType());
            stmt.setInt(3, vehicle.getEntrySlotId());
            stmt.setTimestamp(4, Timestamp.valueOf(vehicle.getEntryTime()));
            stmt.setTimestamp(5, vehicle.getExitTime() != null ? Timestamp.valueOf(vehicle.getExitTime()) : null);
            stmt.setObject(6, vehicle.getDurationMinutes());
            stmt.setObject(7, vehicle.getParkingFee());
            stmt.setString(8, vehicle.getStatus());
            stmt.setBoolean(9, vehicle.isLostTicketPenaltyApplied());
            stmt.setInt(10, vehicle.getVehicleId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a vehicle record
     */
    public boolean delete(int vehicleId) throws SQLException {
        String sql = "DELETE FROM vehicles WHERE vehicle_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vehicleId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Maps a ResultSet row to a Vehicle object
     */
    private Vehicle mapResultSetToVehicle(ResultSet rs) throws SQLException {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleId(rs.getInt("vehicle_id"));
        vehicle.setVehicleNumber(rs.getString("vehicle_number"));
        vehicle.setVehicleType(rs.getString("vehicle_type"));
        vehicle.setEntrySlotId(rs.getInt("entry_slot_id"));
        vehicle.setEntryTime(rs.getTimestamp("entry_time").toLocalDateTime());

        Timestamp exitTime = rs.getTimestamp("exit_time");
        if (exitTime != null) {
            vehicle.setExitTime(exitTime.toLocalDateTime());
        }

        vehicle.setDurationMinutes((Integer) rs.getObject("duration_minutes"));
        vehicle.setParkingFee((Double) rs.getObject("parking_fee"));
        vehicle.setStatus(rs.getString("status"));
        vehicle.setLostTicketPenaltyApplied(rs.getBoolean("lost_ticket_penalty_applied"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            vehicle.setCreatedAt(createdAt.toLocalDateTime());
        }

        return vehicle;
    }
}
