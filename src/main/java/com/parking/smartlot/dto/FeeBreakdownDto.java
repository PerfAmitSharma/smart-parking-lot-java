package com.parking.smartlot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Fee Calculation Breakdown DTO")
public class FeeBreakdownDto {
    @Schema(description = "Duration in minutes")
    private Long durationMinutes;

    @Schema(description = "Hours rounded up")
    private Integer hoursRounded;

    @Schema(description = "Base hourly rate")
    private BigDecimal baseRate;

    @Schema(description = "Grace period in minutes")
    private Integer graceMinutes;

    @Schema(description = "Billable minutes")
    private Long billableMinutes;

    @Schema(description = "Base fee before discounts")
    private BigDecimal baseFee;

    @Schema(description = "Discount amount applied")
    private BigDecimal discountApplied;

    @Schema(description = "Whether minimum charge was applied")
    private Boolean minimumChargeApplied;

    @Schema(description = "Total fee to be charged")
    private BigDecimal totalFee;
}
