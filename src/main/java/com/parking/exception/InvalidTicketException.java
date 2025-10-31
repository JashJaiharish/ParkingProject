package com.parking.exception;

/**
 * Exception thrown when a ticket is not found or invalid
 */
public class InvalidTicketException extends ParkingException {
    public InvalidTicketException(String message) {
        super(message);
    }
}
