package com.parking.smartlot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Vehicle Exit Request DTO")
public class VehicleExitRequest {
    @NotBlank(message = "License plate is required")
    @Schema(description = "Vehicle license plate", example = "ABC-123")
    private String licensePlate;
}
