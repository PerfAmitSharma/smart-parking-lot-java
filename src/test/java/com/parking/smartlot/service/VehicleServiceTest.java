package com.parking.smartlot.service;

import com.parking.smartlot.entity.Vehicle;
import com.parking.smartlot.repository.ParkingSpotRepository;
import com.parking.smartlot.repository.ParkingTransactionRepository;
import com.parking.smartlot.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("Vehicle Service Tests")
class VehicleServiceTest {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private ParkingTransactionRepository transactionRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ParkingSpotRepository parkingSpotRepository;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        vehicleRepository.deleteAll();
        parkingSpotRepository.deleteAll();
        parkingService.initializeParkingLot();
    }

    @Test
    @DisplayName("Should get vehicle by license plate")
    void testGetVehicleByLicensePlate() {
        parkingService.recordEntry("TEST-001", Vehicle.VehicleType.CAR);
        Vehicle vehicle = vehicleService.getVehicleByLicensePlate("TEST-001");

        assertNotNull(vehicle);
        assertEquals("TEST-001", vehicle.getLicensePlate());
        assertEquals(Vehicle.VehicleType.CAR, vehicle.getVehicleType());
    }

    @Test
    @DisplayName("Should get transaction history for vehicle")
    void testGetTransactionHistory() {
        parkingService.recordEntry("HIST-001", Vehicle.VehicleType.CAR);
        List<?> history = vehicleService.getTransactionHistory("HIST-001");

        assertNotNull(history);
        assertEquals(1, history.size());
    }

    @Test
    @DisplayName("Should get currently parked vehicles")
    void testGetCurrentlyParkedVehicles() {
        parkingService.recordEntry("PARKED-001", Vehicle.VehicleType.CAR);
        parkingService.recordEntry("PARKED-002", Vehicle.VehicleType.MOTORCYCLE);

        List<Vehicle> vehicles = vehicleService.getCurrentlyParkedVehicles();

        assertNotNull(vehicles);
        assertEquals(2, vehicles.size());
    }

    @Test
    @DisplayName("Should get parking statistics")
    void testGetStatistics() {
        parkingService.recordEntry("STAT-001", Vehicle.VehicleType.CAR);
        Map<String, Object> stats = vehicleService.getStatistics();

        assertNotNull(stats);
        assertTrue(stats.containsKey("totalTransactions"));
        assertTrue(stats.containsKey("completedTransactions"));
        assertTrue(stats.containsKey("vehicleCount"));
        assertTrue(stats.containsKey("revenueByVehicleType"));
    }

    @Test
    @DisplayName("Should return empty list for non-existent vehicle history")
    void testEmptyTransactionHistory() {
        List<?> history = vehicleService.getTransactionHistory("NON-EXISTENT");
        assertNotNull(history);
        assertEquals(0, history.size());
    }
}
