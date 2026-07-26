package com.parking.smartlot.dto;

import com.parking.smartlot.entity.Vehicle;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Vehicle Entry Request DTO")
public class VehicleEntryRequest {
    @NotBlank(message = "License plate is required")
    @Schema(description = "Vehicle license plate", example = "ABC-123")
    private String licensePlate;

    @NotNull(message = "Vehicle type is required")
    @Schema(description = "Vehicle type", example = "CAR")
    private Vehicle.VehicleType vehicleType;
}
