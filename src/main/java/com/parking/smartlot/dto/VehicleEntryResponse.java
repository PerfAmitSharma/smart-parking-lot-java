package com.parking.smartlot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Vehicle Entry Response DTO")
public class VehicleEntryResponse {
    @Schema(description = "Vehicle ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private String vehicleId;

    @Schema(description = "Transaction ID", example = "550e8400-e29b-41d4-a716-446655440001")
    private String transactionId;

    @Schema(description = "Assigned parking spot ID")
    private String spotId;

    @Schema(description = "Spot number", example = "42")
    private Integer spotNumber;

    @Schema(description = "Floor number", example = "2")
    private Integer floor;

    @Schema(description = "Entry time")
    private LocalDateTime entryTime;

    @Schema(description = "Success message")
    private String message;
}
