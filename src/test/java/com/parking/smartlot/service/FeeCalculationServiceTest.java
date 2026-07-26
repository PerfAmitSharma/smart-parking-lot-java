package com.parking.smartlot.service;

import com.parking.smartlot.dto.FeeBreakdownDto;
import com.parking.smartlot.entity.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("Fee Calculation Service Tests")
class FeeCalculationServiceTest {

    @Autowired
    private FeeCalculationService feeCalculationService;

    private static final BigDecimal GRACE_PERIOD = BigDecimal.valueOf(5);
    private static final BigDecimal CAR_RATE = new BigDecimal("2.00");
    private static final BigDecimal MOTORCYCLE_RATE = new BigDecimal("1.00");
    private static final BigDecimal BUS_RATE = new BigDecimal("3.00");

    @Test
    @DisplayName("Should return zero fee for parking within grace period")
    void testGracePeriodFee() {
        BigDecimal fee = feeCalculationService.calculateFee(Vehicle.VehicleType.CAR, 3L);
        assertEquals(BigDecimal.ZERO, fee);
    }

    @Test
    @DisplayName("Should calculate correct fee for car after grace period")
    void testCarFeeAfterGracePeriod() {
        // 65 minutes: 5 min grace, 60 min billable = 1 hour * $2 = $2
        BigDecimal fee = feeCalculationService.calculateFee(Vehicle.VehicleType.CAR, 65L);
        assertEquals(new BigDecimal("2.00"), fee);
    }

    @Test
    @DisplayName("Should calculate correct fee for motorcycle")
    void testMotorcycleFee() {
        // 65 minutes: 5 min grace, 60 min billable = 1 hour * $1 = $1
        BigDecimal fee = feeCalculationService.calculateFee(Vehicle.VehicleType.MOTORCYCLE, 65L);
        assertEquals(new BigDecimal("1.00"), fee);
    }

    @Test
    @DisplayName("Should calculate correct fee for bus")
    void testBusFee() {
        // 65 minutes: 5 min grace, 60 min billable = 1 hour * $3 = $3
        BigDecimal fee = feeCalculationService.calculateFee(Vehicle.VehicleType.BUS, 65L);
        assertEquals(new BigDecimal("3.00"), fee);
    }

    @Test
    @DisplayName("Should round up partial hours")
    void testPartialHourRounding() {
        // 90 minutes: 5 min grace, 85 min billable = 2 hours (rounded up) * $2 = $4
        BigDecimal fee = feeCalculationService.calculateFee(Vehicle.VehicleType.CAR, 90L);
        assertEquals(new BigDecimal("4.00"), fee);
    }

    @Test
    @DisplayName("Should apply bulk discount for long parking")
    void testBulkDiscount() {
        // 485 minutes: 5 min grace, 480 min billable = 8 hours * $2 = $16
        // With 10% discount = $14.40
        BigDecimal fee = feeCalculationService.calculateFee(Vehicle.VehicleType.CAR, 485L);
        assertEquals(new BigDecimal("14.40"), fee);
    }

    @Test
    @DisplayName("Should provide fee breakdown")
    void testFeeBreakdown() {
        FeeBreakdownDto breakdown = feeCalculationService.getFeeBreakdown(Vehicle.VehicleType.CAR, 90L);

        assertNotNull(breakdown);
        assertEquals(90L, breakdown.getDurationMinutes());
        assertEquals(2, breakdown.getHoursRounded());
        assertEquals(new BigDecimal("2.00"), breakdown.getBaseRate());
        assertEquals(5, breakdown.getGraceMinutes());
        assertEquals(85L, breakdown.getBillableMinutes());
        assertNotNull(breakdown.getTotalFee());
    }

    @Test
    @DisplayName("Should return estimated fees for different durations")
    void testEstimatedFees() {
        Map<String, BigDecimal> estimates = feeCalculationService.getEstimatedFees(Vehicle.VehicleType.CAR);

        assertNotNull(estimates);
        assertTrue(estimates.containsKey("30min"));
        assertTrue(estimates.containsKey("60min"));
        assertTrue(estimates.containsKey("120min"));
        assertTrue(estimates.containsKey("240min"));
        assertTrue(estimates.containsKey("480min"));
    }

    @Test
    @DisplayName("Should return correct hourly rates")
    void testHourlyRates() {
        assertEquals(MOTORCYCLE_RATE, feeCalculationService.getHourlyRate(Vehicle.VehicleType.MOTORCYCLE));
        assertEquals(CAR_RATE, feeCalculationService.getHourlyRate(Vehicle.VehicleType.CAR));
        assertEquals(BUS_RATE, feeCalculationService.getHourlyRate(Vehicle.VehicleType.BUS));
    }

    @Test
    @DisplayName("Should have two decimal places in fees")
    void testFeeDecimalPlaces() {
        BigDecimal fee = feeCalculationService.calculateFee(Vehicle.VehicleType.CAR, 100L);
        assertEquals(2, fee.scale());
    }
}
