package com.webtrak.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Leave balance for an employee for a given year (remaining days).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Leave balance for current year")
public class LeaveBalanceDto {

    @Schema(description = "Calendar year", example = "2025")
    private Integer year;

    @Schema(description = "Remaining leave days", example = "12.00")
    private BigDecimal balanceDays;
}
