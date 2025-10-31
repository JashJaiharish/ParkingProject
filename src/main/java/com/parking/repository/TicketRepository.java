package com.parking.repository;

import com.parking.model.Ticket;
import com.parking.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TicketRepository handles database operations for Ticket entity
 */
public class TicketRepository {
    private final DatabaseConnection dbConnection;

    public TicketRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Finds a ticket by ID
     */
    public Ticket findById(int ticketId) throws SQLException {
        String sql = "SELECT * FROM tickets WHERE ticket_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToTicket(rs);
            }
        }
        return null;
    }

    /**
     * Finds a ticket by ticket number
     */
    public Ticket findByTicketNumber(String ticketNumber) throws SQLException {
        String sql = "SELECT * FROM tickets WHERE ticket_number = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ticketNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToTicket(rs);
            }
        }
        return null;
    }

    /**
     * Finds a ticket by vehicle ID
     */
    public Ticket findByVehicleId(int vehicleId) throws SQLException {
        String sql = "SELECT * FROM tickets WHERE vehicle_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vehicleId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToTicket(rs);
            }
        }
        return null;
    }

    /**
     * Finds all tickets
     */
    public List<Ticket> findAll() throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets ORDER BY issued_at DESC";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tickets.add(mapResultSetToTicket(rs));
            }
        }
        return tickets;
    }

    /**
     * Creates a new ticket
     */
    public int create(Ticket ticket) throws SQLException {
        String sql = "INSERT INTO tickets (ticket_number, vehicle_id, issued_at, is_lost) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, ticket.getTicketNumber());
            stmt.setInt(2, ticket.getVehicleId());
            stmt.setTimestamp(3, Timestamp.valueOf(ticket.getIssuedAt()));
            stmt.setBoolean(4, ticket.isLost());

            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Updates a ticket
     */
    public boolean update(Ticket ticket) throws SQLException {
        String sql = "UPDATE tickets SET ticket_number = ?, vehicle_id = ?, issued_at = ?, is_lost = ? WHERE ticket_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ticket.getTicketNumber());
            stmt.setInt(2, ticket.getVehicleId());
            stmt.setTimestamp(3, Timestamp.valueOf(ticket.getIssuedAt()));
            stmt.setBoolean(4, ticket.isLost());
            stmt.setInt(5, ticket.getTicketId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a ticket
     */
    public boolean delete(int ticketId) throws SQLException {
        String sql = "DELETE FROM tickets WHERE ticket_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Maps a ResultSet row to a Ticket object
     */
    private Ticket mapResultSetToTicket(ResultSet rs) throws SQLException {
        Ticket ticket = new Ticket();
        ticket.setTicketId(rs.getInt("ticket_id"));
        ticket.setTicketNumber(rs.getString("ticket_number"));
        ticket.setVehicleId(rs.getInt("vehicle_id"));
        ticket.setIssuedAt(rs.getTimestamp("issued_at").toLocalDateTime());
        ticket.setLost(rs.getBoolean("is_lost"));

        return ticket;
    }
}
