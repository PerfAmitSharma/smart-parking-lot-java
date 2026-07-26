package com.parking.smartlot.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VehicleNotFoundExceptionTest {

    @Test
    void testConstructorWithMessage() {
        String message = "Vehicle not found";
        VehicleNotFoundException exception = new VehicleNotFoundException(message);

        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testConstructorWithMessageAndCause() {
        String message = "Vehicle not found";
        Throwable cause = new RuntimeException("Database error");
        VehicleNotFoundException exception = new VehicleNotFoundException(message, cause);

        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testIsRuntimeException() {
        VehicleNotFoundException exception = new VehicleNotFoundException("Test");
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void testThrowAndCatch() {
        String message = "Vehicle ID 123 not found";
        assertThrows(VehicleNotFoundException.class, () -> {
            throw new VehicleNotFoundException(message);
        }, message);
    }

    @Test
    void testExceptionMessage() {
        String expectedMessage = "Vehicle with registration ABC123 not found in the parking lot";
        VehicleNotFoundException exception = new VehicleNotFoundException(expectedMessage);

        assertTrue(exception.getMessage().contains("ABC123"));
        assertTrue(exception.getMessage().contains("not found"));
    }

    @Test
    void testCauseChaining() {
        Throwable rootCause = new IllegalArgumentException("Invalid vehicle ID");
        Throwable cause = new RuntimeException("Processing failed", rootCause);
        VehicleNotFoundException exception = new VehicleNotFoundException("Vehicle not found", cause);

        assertEquals(cause, exception.getCause());
        assertEquals(rootCause, exception.getCause().getCause());
    }
}
