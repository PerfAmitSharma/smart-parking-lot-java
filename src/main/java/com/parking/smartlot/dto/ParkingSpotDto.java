package com.parking.smartlot.dto;

import com.parking.smartlot.entity.ParkingSpot;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Parking Spot Data Transfer Object")
public class ParkingSpotDto {
    @Schema(description = "Parking spot ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private String id;

    @Schema(description = "Spot number", example = "1")
    private Integer spotNumber;

    @Schema(description = "Floor number", example = "1")
    private Integer floor;

    @Schema(description = "Spot type", example = "STANDARD")
    private ParkingSpot.SpotType spotType;

    @Schema(description = "Is spot available", example = "true")
    private Boolean isAvailable;

    @Schema(description = "Current vehicle ID if occupied")
    private String currentVehicleId;

    @Schema(description = "Created timestamp")
    private LocalDateTime createdAt;
}
