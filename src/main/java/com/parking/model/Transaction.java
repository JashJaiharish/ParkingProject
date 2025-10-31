package com.parking.model;

import java.time.LocalDateTime;

/**
 * Transaction model represents a payment transaction in the system
 */
public class Transaction {
    private int transactionId;
    private int vehicleId;
    private String transactionType;  // PARKING_FEE or LOST_TICKET_PENALTY
    private double amount;
    private String paymentStatus;  // PENDING, COMPLETED, FAILED
    private LocalDateTime transactionDate;

    // Constructors
    public Transaction() {
    }

    public Transaction(int vehicleId, String transactionType, double amount, String paymentStatus) {
        this.vehicleId = vehicleId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
        this.transactionDate = LocalDateTime.now();
    }

    // Getters and Setters
    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId=" + transactionId +
                ", vehicleId=" + vehicleId +
                ", transactionType='" + transactionType + '\'' +
                ", amount=" + amount +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", transactionDate=" + transactionDate +
                '}';
    }
}
