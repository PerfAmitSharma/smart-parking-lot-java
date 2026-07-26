package com.parking.smartlot.service;

import com.parking.smartlot.dto.ParkingLotStatusDto;
import com.parking.smartlot.dto.VehicleEntryResponse;
import com.parking.smartlot.entity.ParkingSpot;
import com.parking.smartlot.entity.ParkingTransaction;
import com.parking.smartlot.entity.Vehicle;
import com.parking.smartlot.exception.ParkingSpotNotAvailableException;
import com.parking.smartlot.exception.VehicleAlreadyParkedException;
import com.parking.smartlot.exception.VehicleNotFoundException;
import com.parking.smartlot.repository.ParkingSpotRepository;
import com.parking.smartlot.repository.ParkingTransactionRepository;
import com.parking.smartlot.repository.VehicleRepository;
import com.parking.smartlot.util.SpotCompatibilityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ParkingService {

    private final ParkingSpotRepository parkingSpotRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingTransactionRepository transactionRepository;
    private final FeeCalculationService feeCalculationService;

    @Transactional
    public VehicleEntryResponse recordEntry(String licensePlate, Vehicle.VehicleType vehicleType) {
        log.info("Recording entry for vehicle: {} of type: {}", licensePlate, vehicleType);

        // Check if vehicle is already parked
        Optional<Vehicle> existingVehicle = vehicleRepository.findByLicensePlate(licensePlate);
        if (existingVehicle.isPresent() && existingVehicle.get().getStatus() == Vehicle.VehicleStatus.ENTERED) {
            throw new VehicleAlreadyParkedException("Vehicle is already parked: " + licensePlate);
        }

        // Allocate a parking spot
        ParkingSpot spot = allocateSpot(vehicleType);

        // Create vehicle record
        String vehicleId = UUID.randomUUID().toString();
        LocalDateTime entryTime = LocalDateTime.now();

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .licensePlate(licensePlate)
                .vehicleType(vehicleType)
                .entryTime(entryTime)
                .currentSpot(spot)
                .status(Vehicle.VehicleStatus.ENTERED)
                .build();

        vehicleRepository.save(vehicle);

        // Update spot availability
        spot.setIsAvailable(false);
        spot.setCurrentVehicleId(vehicleId);
        parkingSpotRepository.save(spot);

        // Create transaction record
        String transactionId = UUID.randomUUID().toString();
        ParkingTransaction transaction = ParkingTransaction.builder()
                .id(transactionId)
                .vehicle(vehicle)
                .spot(spot)
                .entryTime(entryTime)
                .vehicleType(vehicleType)
                .status(ParkingTransaction.TransactionStatus.PARKED)
                .build();

        transactionRepository.save(transaction);

        log.info("Vehicle entry recorded successfully. Spot assigned: {}, Floor: {}", spot.getSpotNumber(), spot.getFloor());

        return VehicleEntryResponse.builder()
                .vehicleId(vehicleId)
                .transactionId(transactionId)
                .spotId(spot.getId())
                .spotNumber(spot.getSpotNumber())
                .floor(spot.getFloor())
                .entryTime(entryTime)
                .message("Vehicle entry recorded successfully")
                .build();
    }

    @Transactional
    public void recordExit(String licensePlate) {
        log.info("Recording exit for vehicle: {}", licensePlate);

        // Get vehicle details
        Vehicle vehicle = vehicleRepository.findByLicensePlate(licensePlate)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found: " + licensePlate));

        if (vehicle.getStatus() != Vehicle.VehicleStatus.ENTERED) {
            throw new VehicleNotFoundException("Vehicle is not currently parked: " + licensePlate);
        }

        LocalDateTime exitTime = LocalDateTime.now();
        Long durationMinutes = ChronoUnit.MINUTES.between(vehicle.getEntryTime(), exitTime);

        // Calculate fee
        BigDecimal fee = feeCalculationService.calculateFee(vehicle.getVehicleType(), durationMinutes);

        // Free up the parking spot
        ParkingSpot spot = vehicle.getCurrentSpot();
        spot.setIsAvailable(true);
        spot.setCurrentVehicleId(null);
        parkingSpotRepository.save(spot);

        // Update vehicle status
        vehicle.setStatus(Vehicle.VehicleStatus.EXITED);
        vehicleRepository.save(vehicle);

        // Update transaction record
        ParkingTransaction transaction = transactionRepository
                .findByVehicleIdAndStatusNot(vehicle.getId(), ParkingTransaction.TransactionStatus.COMPLETED)
                .orElseThrow(() -> new VehicleNotFoundException("Transaction not found for vehicle: " + licensePlate));

        transaction.setExitTime(exitTime);
        transaction.setDurationMinutes(durationMinutes);
        transaction.setFeeCharged(fee);
        transaction.setStatus(ParkingTransaction.TransactionStatus.COMPLETED);
        transactionRepository.save(transaction);

        log.info("Vehicle exit recorded successfully. Fee charged: {}", fee);
    }

    public ParkingLotStatusDto getParkingLotStatus() {
        log.info("Fetching parking lot status");

        Map<String, ParkingLotStatusDto.SpotTypeStatus> byType = new LinkedHashMap<>();

        for (ParkingSpot.SpotType spotType : ParkingSpot.SpotType.values()) {
            int total = parkingSpotRepository.countBySpotType(spotType);
            int available = parkingSpotRepository.countBySpotTypeAndIsAvailableTrue(spotType);
            int occupied = total - available;

            byType.put(spotType.name(), ParkingLotStatusDto.SpotTypeStatus.builder()
                    .total(total)
                    .available(available)
                    .occupied(occupied)
                    .build());
        }

        int totalSpots = byType.values().stream().mapToInt(s -> s.getTotal()).sum();
        int availableSpots = byType.values().stream().mapToInt(s -> s.getAvailable()).sum();
        int occupiedSpots = totalSpots - availableSpots;
        int occupancyRate = totalSpots > 0
                ? (int) Math.round((occupiedSpots * 100.0) / totalSpots)
                : 0;

        return ParkingLotStatusDto.builder()
                .total(totalSpots)
                .available(availableSpots)
                .occupied(occupiedSpots)
                .occupancyRate(occupancyRate)
                .byType(byType)
                .build();
    }

    @Transactional
    public void initializeParkingLot() {
        log.info("Initializing parking lot");

        long existingSpots = parkingSpotRepository.count();
        if (existingSpots > 0) {
            log.info("Parking lot already initialized with {} spots", existingSpots);
            return;
        }

        int spotNumber = 1;
        int floors = 3;
        Map<ParkingSpot.SpotType, Integer> spotConfig = new LinkedHashMap<>();
        spotConfig.put(ParkingSpot.SpotType.COMPACT, 20);
        spotConfig.put(ParkingSpot.SpotType.STANDARD, 30);
        spotConfig.put(ParkingSpot.SpotType.LARGE, 10);

        List<ParkingSpot> spots = new ArrayList<>();

        for (int floor = 1; floor <= floors; floor++) {
            for (Map.Entry<ParkingSpot.SpotType, Integer> entry : spotConfig.entrySet()) {
                ParkingSpot.SpotType spotType = entry.getKey();
                Integer count = entry.getValue();

                for (int i = 0; i < count; i++) {
                    spots.add(ParkingSpot.builder()
                            .id(UUID.randomUUID().toString())
                            .spotNumber(spotNumber++)
                            .floor(floor)
                            .spotType(spotType)
                            .isAvailable(true)
                            .build());
                }
            }
        }

        parkingSpotRepository.saveAll(spots);
        log.info("Parking lot initialized with {} spots", spots.size());
    }

    private ParkingSpot allocateSpot(Vehicle.VehicleType vehicleType) {
        List<ParkingSpot.SpotType> compatibleSpots = SpotCompatibilityUtil.getCompatibleSpotTypes(vehicleType);

        return parkingSpotRepository.findFirstAvailableSpot(compatibleSpots)
                .orElseThrow(() -> new ParkingSpotNotAvailableException("No available parking spots for vehicle type: " + vehicleType));
    }
}
