package com.parking.smartlot.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParkingSpotNotAvailableExceptionTest {

    @Test
    void testConstructorWithMessage() {
        String message = "Parking spot not available";
        ParkingSpotNotAvailableException exception = new ParkingSpotNotAvailableException(message);

        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testConstructorWithMessageAndCause() {
        String message = "Parking spot not available";
        Throwable cause = new RuntimeException("All spots occupied");
        ParkingSpotNotAvailableException exception = new ParkingSpotNotAvailableException(message, cause);

        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testIsRuntimeException() {
        ParkingSpotNotAvailableException exception = new ParkingSpotNotAvailableException("Test");
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void testThrowAndCatch() {
        String message = "No available parking spots";
        assertThrows(ParkingSpotNotAvailableException.class, () -> {
            throw new ParkingSpotNotAvailableException(message);
        }, message);
    }

    @Test
    void testExceptionMessage() {
        String expectedMessage = "Parking spot B5 is not available for vehicle type SEDAN";
        ParkingSpotNotAvailableException exception = new ParkingSpotNotAvailableException(expectedMessage);

        assertTrue(exception.getMessage().contains("B5"));
        assertTrue(exception.getMessage().contains("not available"));
    }

    @Test
    void testCauseChaining() {
        Throwable rootCause = new IllegalArgumentException("Spot capacity exceeded");
        Throwable cause = new RuntimeException("Allocation failed", rootCause);
        ParkingSpotNotAvailableException exception = new ParkingSpotNotAvailableException("Parking spot not available", cause);

        assertEquals(cause, exception.getCause());
        assertEquals(rootCause, exception.getCause().getCause());
    }
}
