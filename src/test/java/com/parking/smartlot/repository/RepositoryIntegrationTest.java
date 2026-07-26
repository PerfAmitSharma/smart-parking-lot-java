package com.parking.smartlot.repository;

import com.parking.smartlot.entity.ParkingSpot;
import com.parking.smartlot.entity.Vehicle;
import com.parking.smartlot.entity.ParkingTransaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("Repository Integration Tests")
class RepositoryIntegrationTest {

    @Autowired
    private ParkingSpotRepository parkingSpotRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ParkingTransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        vehicleRepository.deleteAll();
        parkingSpotRepository.deleteAll();
    }

    @Test
    @DisplayName("Should save and retrieve parking spot")
    void testParkingSpotRepository() {
        ParkingSpot spot = ParkingSpot.builder()
                .id(UUID.randomUUID().toString())
                .spotNumber(1)
                .floor(1)
                .spotType(ParkingSpot.SpotType.STANDARD)
                .isAvailable(true)
                .build();

        parkingSpotRepository.save(spot);
        Optional<ParkingSpot> retrieved = parkingSpotRepository.findById(spot.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(spot.getSpotNumber(), retrieved.get().getSpotNumber());
    }

    @Test
    @DisplayName("Should find available spots by type")
    void testFindAvailableSpots() {
        // Create multiple spots
        for (int i = 1; i <= 5; i++) {
            ParkingSpot spot = ParkingSpot.builder()
                    .id(UUID.randomUUID().toString())
                    .spotNumber(i)
                    .floor(1)
                    .spotType(ParkingSpot.SpotType.STANDARD)
                    .isAvailable(i <= 3)  // Only first 3 are available
                    .build();
            parkingSpotRepository.save(spot);
        }

        int availableCount = parkingSpotRepository.countBySpotTypeAndIsAvailableTrue(ParkingSpot.SpotType.STANDARD);
        assertEquals(3, availableCount);
    }

    @Test
    @DisplayName("Should save and retrieve vehicle")
    void testVehicleRepository() {
        Vehicle vehicle = Vehicle.builder()
                .id(UUID.randomUUID().toString())
                .licensePlate("TEST-123")
                .vehicleType(Vehicle.VehicleType.CAR)
                .entryTime(LocalDateTime.now())
                .status(Vehicle.VehicleStatus.ENTERED)
                .build();

        vehicleRepository.save(vehicle);
        Optional<Vehicle> retrieved = vehicleRepository.findByLicensePlate("TEST-123");

        assertTrue(retrieved.isPresent());
        assertEquals(vehicle.getLicensePlate(), retrieved.get().getLicensePlate());
    }

    @Test
    @DisplayName("Should save and retrieve transaction")
    void testTransactionRepository() {
        ParkingSpot spot = ParkingSpot.builder()
                .id(UUID.randomUUID().toString())
                .spotNumber(1)
                .floor(1)
                .spotType(ParkingSpot.SpotType.STANDARD)
                .isAvailable(false)
                .build();
        parkingSpotRepository.save(spot);

        Vehicle vehicle = Vehicle.builder()
                .id(UUID.randomUUID().toString())
                .licensePlate("TRANS-001")
                .vehicleType(Vehicle.VehicleType.CAR)
                .entryTime(LocalDateTime.now())
                .status(Vehicle.VehicleStatus.ENTERED)
                .build();
        vehicleRepository.save(vehicle);

        ParkingTransaction transaction = ParkingTransaction.builder()
                .id(UUID.randomUUID().toString())
                .vehicle(vehicle)
                .spot(spot)
                .entryTime(LocalDateTime.now())
                .vehicleType(Vehicle.VehicleType.CAR)
                .status(ParkingTransaction.TransactionStatus.PARKED)
                .build();

        transactionRepository.save(transaction);
        Optional<ParkingTransaction> retrieved = transactionRepository.findById(transaction.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(vehicle.getId(), retrieved.get().getVehicle().getId());
    }

    @Test
    @DisplayName("Should count transactions by status")
    void testCountByStatus() {
        ParkingSpot spot = ParkingSpot.builder()
                .id(UUID.randomUUID().toString())
                .spotNumber(1)
                .floor(1)
                .spotType(ParkingSpot.SpotType.STANDARD)
                .isAvailable(false)
                .build();
        parkingSpotRepository.save(spot);

        Vehicle vehicle = Vehicle.builder()
                .id(UUID.randomUUID().toString())
                .licensePlate("COUNT-001")
                .vehicleType(Vehicle.VehicleType.CAR)
                .entryTime(LocalDateTime.now())
                .status(Vehicle.VehicleStatus.ENTERED)
                .build();
        vehicleRepository.save(vehicle);

        ParkingTransaction transaction = ParkingTransaction.builder()
                .id(UUID.randomUUID().toString())
                .vehicle(vehicle)
                .spot(spot)
                .entryTime(LocalDateTime.now())
                .vehicleType(Vehicle.VehicleType.CAR)
                .status(ParkingTransaction.TransactionStatus.PARKED)
                .build();
        transactionRepository.save(transaction);

        int count = transactionRepository.countByStatus(ParkingTransaction.TransactionStatus.PARKED);
        assertEquals(1, count);
    }
}
