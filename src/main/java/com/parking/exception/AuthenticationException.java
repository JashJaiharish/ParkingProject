package com.parking.exception;

/**
 * Exception thrown when authentication fails
 */
public class AuthenticationException extends ParkingException {
    public AuthenticationException(String message) {
        super(message);
    }
}
