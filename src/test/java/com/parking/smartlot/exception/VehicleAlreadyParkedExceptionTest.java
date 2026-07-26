package com.parking.smartlot.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VehicleAlreadyParkedExceptionTest {

    @Test
    void testConstructorWithMessage() {
        String message = "Vehicle already parked";
        VehicleAlreadyParkedException exception = new VehicleAlreadyParkedException(message);

        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testConstructorWithMessageAndCause() {
        String message = "Vehicle already parked";
        Throwable cause = new RuntimeException("Duplicate entry detected");
        VehicleAlreadyParkedException exception = new VehicleAlreadyParkedException(message, cause);

        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testIsRuntimeException() {
        VehicleAlreadyParkedException exception = new VehicleAlreadyParkedException("Test");
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void testThrowAndCatch() {
        String message = "Vehicle XYZ789 is already parked";
        assertThrows(VehicleAlreadyParkedException.class, () -> {
            throw new VehicleAlreadyParkedException(message);
        }, message);
    }

    @Test
    void testExceptionMessage() {
        String expectedMessage = "Vehicle with registration XYZ789 is already parked in spot A1";
        VehicleAlreadyParkedException exception = new VehicleAlreadyParkedException(expectedMessage);

        assertTrue(exception.getMessage().contains("XYZ789"));
        assertTrue(exception.getMessage().contains("already parked"));
    }

    @Test
    void testCauseChaining() {
        Throwable rootCause = new IllegalStateException("Vehicle status is PARKED");
        Throwable cause = new RuntimeException("Validation failed", rootCause);
        VehicleAlreadyParkedException exception = new VehicleAlreadyParkedException("Vehicle already parked", cause);

        assertEquals(cause, exception.getCause());
        assertEquals(rootCause, exception.getCause().getCause());
    }
}
