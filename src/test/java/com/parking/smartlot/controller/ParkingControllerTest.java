package com.parking.smartlot.controller;

import com.parking.smartlot.dto.VehicleEntryRequest;
import com.parking.smartlot.dto.VehicleExitRequest;
import com.parking.smartlot.entity.Vehicle;
import com.parking.smartlot.repository.ParkingSpotRepository;
import com.parking.smartlot.repository.ParkingTransactionRepository;
import com.parking.smartlot.repository.VehicleRepository;
import com.parking.smartlot.service.ParkingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Parking Controller Tests")
class ParkingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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
    @DisplayName("Should record vehicle entry")
    void testRecordEntry() throws Exception {
        VehicleEntryRequest request = VehicleEntryRequest.builder()
                .licensePlate("ABC-123")
                .vehicleType(Vehicle.VehicleType.CAR)
                .build();

        mockMvc.perform(post("/api/parking/entry")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.vehicleId").isNotEmpty())
                .andExpect(jsonPath("$.data.spotNumber").isNotEmpty());
    }

    @Test
    @DisplayName("Should record vehicle exit")
    void testRecordExit() throws Exception {
        // First, record entry
        VehicleEntryRequest entryRequest = VehicleEntryRequest.builder()
                .licensePlate("ABC-456")
                .vehicleType(Vehicle.VehicleType.CAR)
                .build();

        mockMvc.perform(post("/api/parking/entry")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(entryRequest)))
                .andExpect(status().isCreated());

        // Small delay
        Thread.sleep(100);

        // Then record exit
        VehicleExitRequest exitRequest = VehicleExitRequest.builder()
                .licensePlate("ABC-456")
                .build();

        mockMvc.perform(post("/api/parking/exit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(exitRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("Should get parking lot status")
    void testGetStatus() throws Exception {
        mockMvc.perform(get("/api/parking/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(180))
                .andExpect(jsonPath("$.data.available").value(180))
                .andExpect(jsonPath("$.data.byType").exists());
    }

    @Test
    @DisplayName("Should get currently parked vehicles")
    void testGetCurrentlyParkedVehicles() throws Exception {
        // Record an entry first
        VehicleEntryRequest request = VehicleEntryRequest.builder()
                .licensePlate("TEST-001")
                .vehicleType(Vehicle.VehicleType.CAR)
                .build();

        mockMvc.perform(post("/api/parking/entry")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/parking/current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.count").value(greaterThan(0)))
                .andExpect(jsonPath("$.data.vehicles").isArray());
    }

    @Test
    @DisplayName("Should get vehicle status")
    void testGetVehicleStatus() throws Exception {
        // Record an entry first
        VehicleEntryRequest request = VehicleEntryRequest.builder()
                .licensePlate("STATUS-001")
                .vehicleType(Vehicle.VehicleType.CAR)
                .build();

        mockMvc.perform(post("/api/parking/entry")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/parking/vehicle/STATUS-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.licensePlate").value("STATUS-001"));
    }

    @Test
    @DisplayName("Should get fee estimate")
    void testGetFeeEstimate() throws Exception {
        mockMvc.perform(get("/api/parking/fee-estimate")
                .param("vehicleType", "CAR")
                .param("durationMinutes", "65"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalFee").isNotEmpty());
    }

    @Test
    @DisplayName("Should get estimated fees")
    void testGetEstimatedFees() throws Exception {
        mockMvc.perform(get("/api/parking/estimated-fees")
                .param("vehicleType", "CAR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.estimates").exists())
                .andExpect(jsonPath("$.data.hourlyRate").value(2.0));
    }

    @Test
    @DisplayName("Should get parking statistics")
    void testGetStatistics() throws Exception {
        mockMvc.perform(get("/api/parking/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalTransactions").value(0))
                .andExpect(jsonPath("$.data.vehicleCount").value(0));
    }

    @Test
    @DisplayName("Should handle validation error for invalid entry request")
    void testInvalidEntryRequest() throws Exception {
        VehicleEntryRequest request = VehicleEntryRequest.builder()
                .licensePlate("")  // Empty license plate
                .vehicleType(Vehicle.VehicleType.CAR)
                .build();

        mockMvc.perform(post("/api/parking/entry")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
