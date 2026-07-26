package com.parking.smartlot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Vehicle Exit Response DTO")
public class VehicleExitResponse {
    @Schema(description = "Vehicle ID")
    private String vehicleId;

    @Schema(description = "License plate")
    private String licensePlate;

    @Schema(description = "Exit time")
    private LocalDateTime exitTime;

    @Schema(description = "Duration in minutes")
    private Long durationMinutes;

    @Schema(description = "Fee charged")
    private BigDecimal feeCharged;

    @Schema(description = "Success message")
    private String message;
}
