package com.parking.smartlot.service;

import com.parking.smartlot.dto.FeeBreakdownDto;
import com.parking.smartlot.entity.Vehicle;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class FeeCalculationService {

    @Value("${app.parking.grace-period-minutes:5}")
    private Integer gracePeriodMinutes;

    @Value("${app.parking.bulk-discount-threshold-hours:8}")
    private Integer bulkDiscountThresholdHours;

    @Value("${app.parking.bulk-discount-percent:10}")
    private Integer bulkDiscountPercent;

    @Value("${app.parking.min-charge:0.5}")
    private BigDecimal minCharge;

    private static final java.util.Map<Vehicle.VehicleType, BigDecimal> HOURLY_RATES = 
        new java.util.HashMap<>();

    static {
        HOURLY_RATES.put(Vehicle.VehicleType.MOTORCYCLE, new BigDecimal("1.00"));
        HOURLY_RATES.put(Vehicle.VehicleType.CAR, new BigDecimal("2.00"));
        HOURLY_RATES.put(Vehicle.VehicleType.BUS, new BigDecimal("3.00"));
    }

    public BigDecimal calculateFee(Vehicle.VehicleType vehicleType, Long durationMinutes) {
        BigDecimal baseRate = HOURLY_RATES.getOrDefault(vehicleType, new BigDecimal("1.00"));

        // Apply grace period (free parking for first N minutes)
        if (durationMinutes <= gracePeriodMinutes) {
            return BigDecimal.ZERO;
        }

        // Calculate billable duration (after grace period)
        long billableDurationMinutes = durationMinutes - gracePeriodMinutes;
        double billableDurationHours = billableDurationMinutes / 60.0;

        // Calculate base fee (round up to nearest hour)
        long hoursRounded = Math.round(Math.ceil(billableDurationHours));
        BigDecimal baseFee = baseRate.multiply(new BigDecimal(hoursRounded));

        // Apply bulk discount if applicable
        BigDecimal finalFee = baseFee;
        if (hoursRounded >= bulkDiscountThresholdHours) {
            BigDecimal discountAmount = baseFee.multiply(new BigDecimal(bulkDiscountPercent))
                    .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
            finalFee = baseFee.subtract(discountAmount);
        }

        // Ensure minimum charge is applied
        finalFee = finalFee.max(minCharge);

        // Round to 2 decimal places
        return finalFee.setScale(2, RoundingMode.HALF_UP);
    }

    public FeeBreakdownDto getFeeBreakdown(Vehicle.VehicleType vehicleType, Long durationMinutes) {
        BigDecimal baseRate = HOURLY_RATES.getOrDefault(vehicleType, new BigDecimal("1.00"));
        long billableMinutes = Math.max(0, durationMinutes - gracePeriodMinutes);
        long hoursRounded = Math.round(Math.ceil(billableMinutes / 60.0));
        BigDecimal baseFee = baseRate.multiply(new BigDecimal(hoursRounded));
        BigDecimal discountApplied = BigDecimal.ZERO;

        if (hoursRounded >= bulkDiscountThresholdHours) {
            discountApplied = baseFee.multiply(new BigDecimal(bulkDiscountPercent))
                    .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
        }

        BigDecimal totalFee = baseFee.subtract(discountApplied).max(minCharge)
                .setScale(2, RoundingMode.HALF_UP);

        return FeeBreakdownDto.builder()
                .durationMinutes(durationMinutes)
                .hoursRounded((int) hoursRounded)
                .baseRate(baseRate)
                .graceMinutes(gracePeriodMinutes)
                .billableMinutes(billableMinutes)
                .baseFee(baseFee.setScale(2, RoundingMode.HALF_UP))
                .discountApplied(discountApplied)
                .minimumChargeApplied(totalFee.equals(minCharge))
                .totalFee(totalFee)
                .build();
    }

    public BigDecimal getHourlyRate(Vehicle.VehicleType vehicleType) {
        return HOURLY_RATES.getOrDefault(vehicleType, new BigDecimal("1.00"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public java.util.Map<String, BigDecimal> getEstimatedFees(Vehicle.VehicleType vehicleType) {
        long[] durations = {30, 60, 120, 240, 480};
        java.util.Map<String, BigDecimal> estimates = new java.util.LinkedHashMap<>();

        for (long duration : durations) {
            estimates.put(duration + "min", calculateFee(vehicleType, duration));
        }

        return estimates;
    }
}
