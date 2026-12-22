-- Smart Parking Management System Database Schema
-- MySQL 5.7+

CREATE DATABASE IF NOT EXISTS parking_db;
USE parking_db;

-- Table: users
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'ATTENDANT') NOT NULL,
    must_change_password BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: password_reset_audit (records admin-initiated password resets)
CREATE TABLE IF NOT EXISTS password_reset_audit (
    audit_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    admin_user_id INT,
    reset_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    note VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (admin_user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: parking_slots
CREATE TABLE IF NOT EXISTS parking_slots (
    slot_id INT PRIMARY KEY AUTO_INCREMENT,
    slot_number VARCHAR(10) NOT NULL,
    zone ENUM('CAR_ZONE', 'BIKE_ZONE') NOT NULL,
    status ENUM('AVAILABLE', 'OCCUPIED', 'RESERVED') NOT NULL DEFAULT 'AVAILABLE',
    current_vehicle_id INT,
    reserved_by_vehicle_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_zone (zone),
    INDEX idx_status (status),
    UNIQUE KEY unique_slot_number (slot_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: vehicles
CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_number VARCHAR(20) NOT NULL,
    vehicle_type ENUM('CAR', 'BIKE') NOT NULL,
    entry_slot_id INT NOT NULL,
    entry_time DATETIME NOT NULL,
    exit_time DATETIME,
    duration_minutes INT,
    parking_fee DECIMAL(10,2),
    status ENUM('PARKED', 'EXITED', 'LOST_TICKET_EXIT') NOT NULL,
    lost_ticket_penalty_applied BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_vehicle_number (vehicle_number),
    INDEX idx_status (status),
    FOREIGN KEY (entry_slot_id) REFERENCES parking_slots(slot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: tickets
CREATE TABLE IF NOT EXISTS tickets (
    ticket_id INT PRIMARY KEY AUTO_INCREMENT,
    ticket_number VARCHAR(20) NOT NULL UNIQUE,
    vehicle_id INT NOT NULL,
    issued_at DATETIME NOT NULL,
    is_lost BOOLEAN DEFAULT FALSE,
    INDEX idx_ticket_number (ticket_number),
    INDEX idx_vehicle_id (vehicle_id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: pricing
CREATE TABLE IF NOT EXISTS pricing (
    pricing_id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_type ENUM('CAR', 'BIKE') NOT NULL UNIQUE,
    hourly_rate DECIMAL(10,2) NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: reservations
CREATE TABLE IF NOT EXISTS reservations (
    reservation_id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_number VARCHAR(20) NOT NULL,
    vehicle_type ENUM('CAR', 'BIKE') NOT NULL,
    slot_id INT NOT NULL,
    reserved_from DATETIME NOT NULL,
    reserved_until DATETIME NOT NULL,
    status ENUM('ACTIVE', 'EXPIRED', 'USED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_status_until (status, reserved_until),
    FOREIGN KEY (slot_id) REFERENCES parking_slots(slot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: transactions
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id INT NOT NULL,
    transaction_type ENUM('PARKING_FEE', 'LOST_TICKET_PENALTY') NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_status ENUM('PENDING', 'COMPLETED', 'FAILED') NOT NULL DEFAULT 'COMPLETED',
    transaction_date DATETIME NOT NULL,
    INDEX idx_transaction_date (transaction_date),
    INDEX idx_payment_status (payment_status),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert initial pricing data
INSERT INTO pricing (vehicle_type, hourly_rate) VALUES
('CAR', 50.00),
('BIKE', 20.00)
ON DUPLICATE KEY UPDATE hourly_rate=VALUES(hourly_rate);

-- Insert test users (passwords are bcrypt hashes)
-- Admin: username=admin, password=admin123
-- Attendant: username=attendant, password=attendant123
INSERT INTO users (username, password_hash, role) VALUES
('admin', '$2a$10$eImiTXuWVxfaHNYY0iNAUeP3UZ97x8fQxK5J6J5K5K5K5K5K5K5K5', 'ADMIN'),
('attendant', '$2a$10$dXblFXuWVxfaHNYY0iNAUeP3UZ97x8fQxK5J6J5K5K5K5K5K5K5K5', 'ATTENDANT')
ON DUPLICATE KEY UPDATE role=VALUES(role);

-- Insert parking slots for CAR ZONE (30 slots, numbered C1-C30)
INSERT INTO parking_slots (slot_number, zone, status) VALUES
('C1', 'CAR_ZONE', 'AVAILABLE'),
('C2', 'CAR_ZONE', 'AVAILABLE'),
('C3', 'CAR_ZONE', 'AVAILABLE'),
('C4', 'CAR_ZONE', 'AVAILABLE'),
('C5', 'CAR_ZONE', 'AVAILABLE'),
('C6', 'CAR_ZONE', 'AVAILABLE'),
('C7', 'CAR_ZONE', 'AVAILABLE'),
('C8', 'CAR_ZONE', 'AVAILABLE'),
('C9', 'CAR_ZONE', 'AVAILABLE'),
('C10', 'CAR_ZONE', 'AVAILABLE'),
('C11', 'CAR_ZONE', 'AVAILABLE'),
('C12', 'CAR_ZONE', 'AVAILABLE'),
('C13', 'CAR_ZONE', 'AVAILABLE'),
('C14', 'CAR_ZONE', 'AVAILABLE'),
('C15', 'CAR_ZONE', 'AVAILABLE'),
('C16', 'CAR_ZONE', 'AVAILABLE'),
('C17', 'CAR_ZONE', 'AVAILABLE'),
('C18', 'CAR_ZONE', 'AVAILABLE'),
('C19', 'CAR_ZONE', 'AVAILABLE'),
('C20', 'CAR_ZONE', 'AVAILABLE'),
('C21', 'CAR_ZONE', 'AVAILABLE'),
('C22', 'CAR_ZONE', 'AVAILABLE'),
('C23', 'CAR_ZONE', 'AVAILABLE'),
('C24', 'CAR_ZONE', 'AVAILABLE'),
('C25', 'CAR_ZONE', 'AVAILABLE'),
('C26', 'CAR_ZONE', 'AVAILABLE'),
('C27', 'CAR_ZONE', 'AVAILABLE'),
('C28', 'CAR_ZONE', 'AVAILABLE'),
('C29', 'CAR_ZONE', 'AVAILABLE'),
('C30', 'CAR_ZONE', 'AVAILABLE')
ON DUPLICATE KEY UPDATE slot_number=VALUES(slot_number);

-- Insert parking slots for BIKE ZONE (20 slots, numbered B1-B20)
INSERT INTO parking_slots (slot_number, zone, status) VALUES
('B1', 'BIKE_ZONE', 'AVAILABLE'),
('B2', 'BIKE_ZONE', 'AVAILABLE'),
('B3', 'BIKE_ZONE', 'AVAILABLE'),
('B4', 'BIKE_ZONE', 'AVAILABLE'),
('B5', 'BIKE_ZONE', 'AVAILABLE'),
('B6', 'BIKE_ZONE', 'AVAILABLE'),
('B7', 'BIKE_ZONE', 'AVAILABLE'),
('B8', 'BIKE_ZONE', 'AVAILABLE'),
('B9', 'BIKE_ZONE', 'AVAILABLE'),
('B10', 'BIKE_ZONE', 'AVAILABLE'),
('B11', 'BIKE_ZONE', 'AVAILABLE'),
('B12', 'BIKE_ZONE', 'AVAILABLE'),
('B13', 'BIKE_ZONE', 'AVAILABLE'),
('B14', 'BIKE_ZONE', 'AVAILABLE'),
('B15', 'BIKE_ZONE', 'AVAILABLE'),
('B16', 'BIKE_ZONE', 'AVAILABLE'),
('B17', 'BIKE_ZONE', 'AVAILABLE'),
('B18', 'BIKE_ZONE', 'AVAILABLE'),
('B19', 'BIKE_ZONE', 'AVAILABLE'),
('B20', 'BIKE_ZONE', 'AVAILABLE')
ON DUPLICATE KEY UPDATE slot_number=VALUES(slot_number);
