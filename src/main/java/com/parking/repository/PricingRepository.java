package com.parking.repository;

import com.parking.model.Pricing;
import com.parking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PricingRepository handles database operations for Pricing entity
 */
public class PricingRepository {
    private final DatabaseConnection dbConnection;

    public PricingRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Finds pricing by ID
     */
    public Pricing findById(int pricingId) throws SQLException {
        String sql = "SELECT * FROM pricing WHERE pricing_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pricingId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToPricing(rs);
            }
        }
        return null;
    }

    /**
     * Finds pricing by vehicle type
     */
    public Pricing findByVehicleType(String vehicleType) throws SQLException {
        String sql = "SELECT * FROM pricing WHERE vehicle_type = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, vehicleType);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToPricing(rs);
            }
        }
        return null;
    }

    /**
     * Finds all pricing records
     */
    public List<Pricing> findAll() throws SQLException {
        List<Pricing> pricings = new ArrayList<>();
        String sql = "SELECT * FROM pricing";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                pricings.add(mapResultSetToPricing(rs));
            }
        }
        return pricings;
    }

    /**
     * Creates new pricing record
     */
    public int create(Pricing pricing) throws SQLException {
        String sql = "INSERT INTO pricing (vehicle_type, hourly_rate) VALUES (?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, pricing.getVehicleType());
            stmt.setDouble(2, pricing.getHourlyRate());

            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Updates pricing record
     */
    public boolean update(Pricing pricing) throws SQLException {
        String sql = "UPDATE pricing SET vehicle_type = ?, hourly_rate = ? WHERE pricing_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pricing.getVehicleType());
            stmt.setDouble(2, pricing.getHourlyRate());
            stmt.setInt(3, pricing.getPricingId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Deletes pricing record
     */
    public boolean delete(int pricingId) throws SQLException {
        String sql = "DELETE FROM pricing WHERE pricing_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pricingId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Maps a ResultSet row to a Pricing object
     */
    private Pricing mapResultSetToPricing(ResultSet rs) throws SQLException {
        Pricing pricing = new Pricing();
        pricing.setPricingId(rs.getInt("pricing_id"));
        pricing.setVehicleType(rs.getString("vehicle_type"));
        pricing.setHourlyRate(rs.getDouble("hourly_rate"));

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            pricing.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return pricing;
    }
}
