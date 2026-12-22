package com.parking.util;

/**
 * Constants class contains all fixed values used throughout the system.
 */
public class Constants {

    // Pricing Constants
    public static final double CAR_HOURLY_RATE = 50.00;  // ₹50 per hour for cars
    public static final double BIKE_HOURLY_RATE = 30.00; // ₹30 per hour for bikes
    public static final double CAR_MINIMUM_CHARGE = 50.00;  // Minimum charge for cars
    public static final double BIKE_MINIMUM_CHARGE = 30.00; // Minimum charge for bikes

    // Parking Zones
    public static final int CAR_ZONE_TOTAL_SLOTS = 30;
    public static final int BIKE_ZONE_TOTAL_SLOTS = 20;
    public static final String CAR_ZONE_LAYOUT = "5 rows × 6 columns";
    public static final String BIKE_ZONE_LAYOUT = "4 rows × 5 columns";

    // Slot Numbering
    public static final String CAR_SLOT_PREFIX = "C";
    public static final String BIKE_SLOT_PREFIX = "B";

    // Penalties & Fees
    public static final double LOST_TICKET_PENALTY = 100.00;
    public static final double FEE_ROUNDING_PRECISION = 0.50;  // Round to nearest 50 paise

    // Ticket Format
    public static final String TICKET_PREFIX = "TKT";
    public static final String TICKET_DATE_FORMAT = "yyyyMMdd";

    // Reservation
    public static final int DEFAULT_RESERVATION_DURATION_HOURS = 2;
    public static final int RESERVATION_EXPIRATION_CHECK_INTERVAL_MINUTES = 5;
    public static final int RESERVATION_EXPIRATION_WARNING_MINUTES = 15;

    // Dashboard
    public static final int ATTENDANT_DASHBOARD_REFRESH_SECONDS = 2;
    public static final int ADMIN_DASHBOARD_REPORT_LOOKBACK_DAYS = 30;
    public static final int ADMIN_DASHBOARD_CHART_LOOKBACK_DAYS = 7;

    // Database
    public static final int CONNECTION_POOL_SIZE = 10;
    public static final int CONNECTION_TIMEOUT_SECONDS = 30;

    // Enum Values
    public static final String ZONE_CAR = "CAR_ZONE";
    public static final String ZONE_BIKE = "BIKE_ZONE";

    public static final String STATUS_AVAILABLE = "AVAILABLE";
    public static final String STATUS_OCCUPIED = "OCCUPIED";
    public static final String STATUS_RESERVED = "RESERVED";

    public static final String VEHICLE_TYPE_CAR = "CAR";
    public static final String VEHICLE_TYPE_BIKE = "BIKE";

    public static final String VEHICLE_STATUS_PARKED = "PARKED";
    public static final String VEHICLE_STATUS_EXITED = "EXITED";
    public static final String VEHICLE_STATUS_LOST_TICKET = "LOST_TICKET_EXIT";
    // Legacy name used in some service code
    public static final String VEHICLE_STATUS_LOST_TICKET_EXIT = "LOST_TICKET_EXIT";

    public static final String RESERVATION_STATUS_ACTIVE = "ACTIVE";
    public static final String RESERVATION_STATUS_EXPIRED = "EXPIRED";
    public static final String RESERVATION_STATUS_USED = "USED";

    public static final String TRANSACTION_TYPE_PARKING_FEE = "PARKING_FEE";
    public static final String TRANSACTION_TYPE_LOST_TICKET_PENALTY = "LOST_TICKET_PENALTY";

    public static final String PAYMENT_STATUS_COMPLETED = "COMPLETED";
    public static final String PAYMENT_STATUS_PENDING = "PENDING";
    public static final String PAYMENT_STATUS_FAILED = "FAILED";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_ATTENDANT = "ATTENDANT";

    // UI Constants
    public static final int WINDOW_WIDTH = 1200;
    public static final int WINDOW_HEIGHT = 800;
    public static final String APP_TITLE = "Smart Parking Management System";

    // Private constructor to prevent instantiation
    private Constants() {
        throw new AssertionError("Cannot instantiate Constants class");
    }
}
