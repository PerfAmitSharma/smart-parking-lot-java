package com.parking.smartlot.controller;

import com.parking.smartlot.dto.*;
import com.parking.smartlot.entity.Vehicle;
import com.parking.smartlot.service.FeeCalculationService;
import com.parking.smartlot.service.ParkingService;
import com.parking.smartlot.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parking")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Parking Management", description = "APIs for parking lot management")
public class ParkingController {

    private final ParkingService parkingService;
    private final VehicleService vehicleService;
    private final FeeCalculationService feeCalculationService;

    @PostMapping("/entry")
    @Operation(summary = "Record vehicle entry", description = "Record a vehicle entering the parking lot")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Vehicle entry recorded"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<ApiResponse<VehicleEntryResponse>> recordEntry(
            @Valid @RequestBody VehicleEntryRequest request) {
        log.info("Received entry request for vehicle: {}", request.getLicensePlate());
        VehicleEntryResponse response = parkingService.recordEntry(
                request.getLicensePlate(),
                request.getVehicleType()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vehicle entry recorded successfully", response));
    }

    @PostMapping("/exit")
    @Operation(summary = "Record vehicle exit", description = "Record a vehicle exiting the parking lot")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Vehicle exit recorded"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    public ResponseEntity<ApiResponse<Void>> recordExit(
            @Valid @RequestBody VehicleExitRequest request) {
        log.info("Received exit request for vehicle: {}", request.getLicensePlate());
        parkingService.recordExit(request.getLicensePlate());
        return ResponseEntity.ok(ApiResponse.success("Vehicle exit recorded successfully", null));
    }

    @GetMapping("/status")
    @Operation(summary = "Get parking lot status", description = "Get current status of parking lot")
    public ResponseEntity<ApiResponse<ParkingLotStatusDto>> getStatus() {
        log.info("Fetching parking lot status");
        ParkingLotStatusDto status = parkingService.getParkingLotStatus();
        return ResponseEntity.ok(ApiResponse.success(status));
    }

    @GetMapping("/current")
    @Operation(summary = "Get currently parked vehicles", description = "Get list of all currently parked vehicles")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentlyParkedVehicles() {
        log.info("Fetching currently parked vehicles");
        List<Vehicle> vehicles = vehicleService.getCurrentlyParkedVehicles();
        Map<String, Object> response = Map.of(
                "count", vehicles.size(),
                "vehicles", vehicles
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/vehicle/{licensePlate}")
    @Operation(summary = "Get vehicle status", description = "Get status of a specific vehicle")
    public ResponseEntity<ApiResponse<Vehicle>> getVehicleStatus(
            @Parameter(description = "License plate of the vehicle") @PathVariable String licensePlate) {
        log.info("Fetching status for vehicle: {}", licensePlate);
        Vehicle vehicle = vehicleService.getVehicleByLicensePlate(licensePlate);
        return ResponseEntity.ok(ApiResponse.success(vehicle));
    }

    @GetMapping("/fee-estimate")
    @Operation(summary = "Get fee estimate", description = "Get fee estimate for a specific parking duration")
    public ResponseEntity<ApiResponse<FeeBreakdownDto>> getFeeEstimate(
            @Parameter(description = "Vehicle type") @RequestParam Vehicle.VehicleType vehicleType,
            @Parameter(description = "Duration in minutes") @RequestParam Long durationMinutes) {
        log.info("Calculating fee estimate for vehicleType: {}, duration: {}", vehicleType, durationMinutes);
        FeeBreakdownDto breakdown = feeCalculationService.getFeeBreakdown(vehicleType, durationMinutes);
        return ResponseEntity.ok(ApiResponse.success(breakdown));
    }

    @GetMapping("/estimated-fees")
    @Operation(summary = "Get estimated fees", description = "Get estimated fees for different parking durations")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getEstimatedFees(
            @Parameter(description = "Vehicle type") @RequestParam Vehicle.VehicleType vehicleType) {
        log.info("Fetching estimated fees for vehicleType: {}", vehicleType);
        Map<String, java.math.BigDecimal> estimates = feeCalculationService.getEstimatedFees(vehicleType);
        Map<String, Object> response = Map.of(
                "vehicleType", vehicleType,
                "estimates", estimates,
                "hourlyRate", feeCalculationService.getHourlyRate(vehicleType)
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get statistics", description = "Get parking lot statistics and revenue information")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        log.info("Fetching parking lot statistics");
        Map<String, Object> stats = vehicleService.getStatistics();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @PostMapping("/initialize")
    @Operation(summary = "Initialize parking lot", description = "Initialize the parking lot with default spots")
    public ResponseEntity<ApiResponse<String>> initializeLot() {
        log.info("Initializing parking lot");
        parkingService.initializeParkingLot();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Parking lot initialized successfully", ""));
    }

    @GetMapping("/transaction-history/{licensePlate}")
    @Operation(summary = "Get transaction history", description = "Get transaction history for a specific vehicle")
    public ResponseEntity<ApiResponse<Object>> getTransactionHistory(
            @Parameter(description = "License plate of the vehicle") @PathVariable String licensePlate) {
        log.info("Fetching transaction history for vehicle: {}", licensePlate);
        Map<String, Object> response = Map.of(
                "licensePlate", licensePlate,
                "transactions", vehicleService.getTransactionHistory(licensePlate)
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
