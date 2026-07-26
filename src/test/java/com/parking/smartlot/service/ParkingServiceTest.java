package com.parking.smartlot.service;

import com.parking.smartlot.dto.VehicleEntryResponse;
import com.parking.smartlot.dto.ParkingLotStatusDto;
import com.parking.smartlot.entity.ParkingSpot;
import com.parking.smartlot.entity.Vehicle;
import com.parking.smartlot.entity.ParkingTransaction;
import com.parking.smartlot.exception.ParkingSpotNotAvailableException;
import com.parking.smartlot.exception.VehicleNotFoundException;
import com.parking.smartlot.repository.ParkingSpotRepository;
import com.parking.smartlot.repository.VehicleRepository;
import com.parking.smartlot.repository.ParkingTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("Parking Service Tests")
class ParkingServiceTest {

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private ParkingSpotRepository parkingSpotRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ParkingTransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        // Clear all data before each test
        transactionRepository.deleteAll();
        vehicleRepository.deleteAll();
        parkingSpotRepository.deleteAll();

        // Initialize parking lot for each test
        parkingService.initializeParkingLot();
    }

    @Test
    @DisplayName("Should initialize parking lot successfully")
    void testInitializeParkingLot() {
        long spotCount = parkingSpotRepository.count();
        assertEquals(180, spotCount); // 3 floors * (20 + 30 + 10) spots
    }

    @Test
    @DisplayName("Should record vehicle entry successfully")
    void testRecordEntry() {
        VehicleEntryResponse response = parkingService.recordEntry("ABC-001", Vehicle.VehicleType.CAR);

        assertNotNull(response);
        assertNotNull(response.getVehicleId());
        assertNotNull(response.getTransactionId());
        assertNotNull(response.getSpotId());
        assertNotNull(response.getSpotNumber());
        assertNotNull(response.getFloor());

        // Verify vehicle is in database
        Vehicle vehicle = vehicleRepository.findByLicensePlate("ABC-001").orElse(null);
        assertNotNull(vehicle);
        assertEquals(Vehicle.VehicleStatus.ENTERED, vehicle.getStatus());
    }

    @Test
    @DisplayName("Should allocate spot based on vehicle type")
    void testSpotAllocationByVehicleType() {
        VehicleEntryResponse motorcycle = parkingService.recordEntry("MOTO-001", Vehicle.VehicleType.MOTORCYCLE);
        VehicleEntryResponse car = parkingService.recordEntry("CAR-001", Vehicle.VehicleType.CAR);
        VehicleEntryResponse bus = parkingService.recordEntry("BUS-001", Vehicle.VehicleType.BUS);

        assertNotNull(motorcycle.getSpotId());
        assertNotNull(car.getSpotId());
        assertNotNull(bus.getSpotId());
        assertNotEquals(motorcycle.getSpotId(), car.getSpotId());
        assertNotEquals(car.getSpotId(), bus.getSpotId());
    }

    @Test
    @DisplayName("Should record vehicle exit and update transaction")
    void testRecordExit() {
        parkingService.recordEntry("ABC-002", Vehicle.VehicleType.CAR);
        
        // Small delay to ensure duration > 0
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        parkingService.recordExit("ABC-002");

        Vehicle vehicle = vehicleRepository.findByLicensePlate("ABC-002").orElse(null);
        assertNotNull(vehicle);
        assertEquals(Vehicle.VehicleStatus.EXITED, vehicle.getStatus());

        List<ParkingTransaction> transactions = transactionRepository.findByVehicleLicensePlate("ABC-002");
        assertEquals(1, transactions.size());
        assertEquals(ParkingTransaction.TransactionStatus.COMPLETED, transactions.get(0).getStatus());
        assertNotNull(transactions.get(0).getFeeCharged());
    }

    @Test
    @DisplayName("Should throw exception when no spots available")
    void testNoSpotsAvailable() {
        // Fill in order matching spot allocation priority (larger spots first)
        for (int i = 0; i < 30; i++) {
            parkingService.recordEntry("BUS-" + i, Vehicle.VehicleType.BUS);
        }

        for (int i = 0; i < 90; i++) {
            parkingService.recordEntry("CAR-" + i, Vehicle.VehicleType.CAR);
        }

        for (int i = 0; i < 60; i++) {
            parkingService.recordEntry("MOTO-" + i, Vehicle.VehicleType.MOTORCYCLE);
        }

        assertThrows(ParkingSpotNotAvailableException.class, () -> {
            parkingService.recordEntry("MOTO-60", Vehicle.VehicleType.MOTORCYCLE);
        });
    }

    @Test
    @DisplayName("Should get parking lot status")
    void testGetParkingLotStatus() {
        parkingService.recordEntry("CAR-TEST", Vehicle.VehicleType.CAR);

        ParkingLotStatusDto status = parkingService.getParkingLotStatus();

        assertNotNull(status);
        assertEquals(180, status.getTotal());
        assertEquals(179, status.getAvailable());
        assertEquals(1, status.getOccupied());
        assertTrue(status.getOccupancyRate() > 0);
    }

    @Test
    @DisplayName("Should throw exception when exiting non-existent vehicle")
    void testExitNonExistentVehicle() {
        assertThrows(VehicleNotFoundException.class, () -> {
            parkingService.recordExit("NON-EXISTENT");
        });
    }

    @Test
    @DisplayName("Should prioritize lower floors for spot allocation")
    void testLowerFloorPriority() {
        VehicleEntryResponse response1 = parkingService.recordEntry("CAR-001", Vehicle.VehicleType.CAR);
        VehicleEntryResponse response2 = parkingService.recordEntry("CAR-002", Vehicle.VehicleType.CAR);

        // Both should be on floor 1 (lowest)
        assertEquals(1, response1.getFloor());
        assertEquals(1, response2.getFloor());
    }
}
