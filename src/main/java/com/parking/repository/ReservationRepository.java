package com.parking.repository;

import com.parking.model.Reservation;
import com.parking.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ReservationRepository handles database operations for Reservation entity
 */
public class ReservationRepository {
    private final DatabaseConnection dbConnection;

    public ReservationRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Finds a reservation by ID
     */
    public Reservation findById(int reservationId) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE reservation_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToReservation(rs);
            }
        }
        return null;
    }

    /**
     * Finds all active reservations
     */
    public List<Reservation> findAllActive() throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE status = 'ACTIVE'";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        }
        return reservations;
    }

    /**
     * Finds expired reservations
     */
    public List<Reservation> findExpiredReservations() throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE status = 'ACTIVE' AND reserved_until < NOW()";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        }
        return reservations;
    }

    /**
     * Finds all reservations by slot ID
     */
    public List<Reservation> findBySlotId(int slotId) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE slot_id = ? ORDER BY reserved_from DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, slotId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        }
        return reservations;
    }

    /**
     * Finds all reservations for a vehicle number
     */
    public List<Reservation> findByVehicleNumber(String vehicleNumber) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE vehicle_number = ? ORDER BY reserved_from DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, vehicleNumber);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        }
        return reservations;
    }

    /**
     * Creates a new reservation
     */
    public int create(Reservation reservation) throws SQLException {
        String sql = "INSERT INTO reservations (vehicle_number, vehicle_type, slot_id, reserved_from, reserved_until, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, reservation.getVehicleNumber());
            stmt.setString(2, reservation.getVehicleType());
            stmt.setInt(3, reservation.getSlotId());
            stmt.setTimestamp(4, Timestamp.valueOf(reservation.getReservedFrom()));
            stmt.setTimestamp(5, Timestamp.valueOf(reservation.getReservedUntil()));
            stmt.setString(6, reservation.getStatus());

            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Updates a reservation
     */
    public boolean update(Reservation reservation) throws SQLException {
        String sql = "UPDATE reservations SET vehicle_number = ?, vehicle_type = ?, slot_id = ?, " +
                     "reserved_from = ?, reserved_until = ?, status = ? WHERE reservation_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, reservation.getVehicleNumber());
            stmt.setString(2, reservation.getVehicleType());
            stmt.setInt(3, reservation.getSlotId());
            stmt.setTimestamp(4, Timestamp.valueOf(reservation.getReservedFrom()));
            stmt.setTimestamp(5, Timestamp.valueOf(reservation.getReservedUntil()));
            stmt.setString(6, reservation.getStatus());
            stmt.setInt(7, reservation.getReservationId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a reservation
     */
    public boolean delete(int reservationId) throws SQLException {
        String sql = "DELETE FROM reservations WHERE reservation_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservationId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Maps a ResultSet row to a Reservation object
     */
    private Reservation mapResultSetToReservation(ResultSet rs) throws SQLException {
        Reservation reservation = new Reservation();
        reservation.setReservationId(rs.getInt("reservation_id"));
        reservation.setVehicleNumber(rs.getString("vehicle_number"));
        reservation.setVehicleType(rs.getString("vehicle_type"));
        reservation.setSlotId(rs.getInt("slot_id"));
        reservation.setReservedFrom(rs.getTimestamp("reserved_from").toLocalDateTime());
        reservation.setReservedUntil(rs.getTimestamp("reserved_until").toLocalDateTime());
        reservation.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            reservation.setCreatedAt(createdAt.toLocalDateTime());
        }

        return reservation;
    }
}
