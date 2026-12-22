package com.parking.repository;

import com.parking.model.Transaction;
import com.parking.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TransactionRepository handles database operations for Transaction entity
 */
public class TransactionRepository {
    private final DatabaseConnection dbConnection;

    public TransactionRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Finds a transaction by ID
     */
    public Transaction findById(int transactionId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE transaction_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transactionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToTransaction(rs);
            }
        }
        return null;
    }

    /**
     * Finds all transactions for a vehicle
     */
    public List<Transaction> findByVehicleId(int vehicleId) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE vehicle_id = ? ORDER BY transaction_date DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vehicleId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        }
        return transactions;
    }

    /**
     * Finds all transactions on a given date
     */
    public List<Transaction> findByDate(LocalDateTime date) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE DATE(transaction_date) = DATE(?) ORDER BY transaction_date DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(date));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        }
        return transactions;
    }

    /**
     * Finds all transactions
     */
    public List<Transaction> findAll() throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY transaction_date DESC";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        }
        return transactions;
    }

    /**
     * Gets total amount for a given date
     */
    public double getTotalByDate(LocalDateTime date) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0.0) as total FROM transactions WHERE DATE(transaction_date) = DATE(?) AND payment_status = 'COMPLETED'";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(date));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }
        }
        return 0.0;
    }

    /**
     * Creates a new transaction
     */
    public int create(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (vehicle_id, transaction_type, amount, payment_status, transaction_date) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, transaction.getVehicleId());
            stmt.setString(2, transaction.getTransactionType());
            stmt.setDouble(3, transaction.getAmount());
            stmt.setString(4, transaction.getPaymentStatus());
            stmt.setTimestamp(5, Timestamp.valueOf(transaction.getTransactionDate()));

            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Updates a transaction
     */
    public boolean update(Transaction transaction) throws SQLException {
        String sql = "UPDATE transactions SET vehicle_id = ?, transaction_type = ?, amount = ?, " +
                     "payment_status = ?, transaction_date = ? WHERE transaction_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transaction.getVehicleId());
            stmt.setString(2, transaction.getTransactionType());
            stmt.setDouble(3, transaction.getAmount());
            stmt.setString(4, transaction.getPaymentStatus());
            stmt.setTimestamp(5, Timestamp.valueOf(transaction.getTransactionDate()));
            stmt.setInt(6, transaction.getTransactionId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a transaction
     */
    public boolean delete(int transactionId) throws SQLException {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transactionId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Maps a ResultSet row to a Transaction object
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getInt("transaction_id"));
        transaction.setVehicleId(rs.getInt("vehicle_id"));
        transaction.setTransactionType(rs.getString("transaction_type"));
        transaction.setAmount(rs.getDouble("amount"));
        transaction.setPaymentStatus(rs.getString("payment_status"));
        transaction.setTransactionDate(rs.getTimestamp("transaction_date").toLocalDateTime());

        return transaction;
    }
}
