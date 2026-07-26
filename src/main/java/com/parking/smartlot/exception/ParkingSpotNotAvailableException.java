package com.parking.smartlot.exception;

public class ParkingSpotNotAvailableException extends RuntimeException {
    public ParkingSpotNotAvailableException(String message) {
        super(message);
    }

    public ParkingSpotNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
