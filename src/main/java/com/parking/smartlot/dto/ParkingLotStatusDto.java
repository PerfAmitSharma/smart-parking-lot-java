package com.parking.smartlot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Parking Lot Status DTO")
public class ParkingLotStatusDto {
    @Schema(description = "Total parking spots")
    private Integer total;

    @Schema(description = "Available parking spots")
    private Integer available;

    @Schema(description = "Occupied parking spots")
    private Integer occupied;

    @Schema(description = "Occupancy rate percentage")
    private Integer occupancyRate;

    @Schema(description = "Status by spot type")
    private Map<String, SpotTypeStatus> byType;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SpotTypeStatus {
        private Integer total;
        private Integer available;
        private Integer occupied;
    }
}
