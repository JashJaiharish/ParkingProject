package com.parking.exception;

/**
 * Exception thrown when no parking slots are available
 */
public class SlotNotAvailableException extends ParkingException {
    public SlotNotAvailableException(String message) {
        super(message);
    }
}
