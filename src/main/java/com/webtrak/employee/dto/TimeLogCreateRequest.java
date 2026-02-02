package com.webtrak.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request body for POST /api/time-log. Only these fields are sent; id, employeeId, approved are set by the server.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create a time log entry. Max 3 hours per entry, one per day.")
public class TimeLogCreateRequest {

    @NotNull(message = "logDate is required")
    @Schema(description = "Date of the log entry", example = "2026-01-31", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate logDate;

    @NotNull(message = "hours is required")
    @DecimalMin(value = "0.5", message = "hours must be at least 0.5")
    @DecimalMax(value = "3", message = "hours must be at most 3")
    @Schema(description = "Hours worked (max 3 per entry)", example = "2.5", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal hours;

    @Schema(description = "Description of work done", example = "Feature development")
    private String description;
}
