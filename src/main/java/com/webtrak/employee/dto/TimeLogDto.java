package com.webtrak.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response DTO for time log. Max 3 hours per entry, one per day, no edit after approval.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Time log entry (response). id, employeeId, approved are set by the server.")
public class TimeLogDto {

    @Schema(description = "Time log ID (set by server)", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
    @Schema(description = "Employee ID (set by server from X-User-Id)", accessMode = Schema.AccessMode.READ_ONLY)
    private Long employeeId;
    @Schema(description = "Date of the log entry")
    private LocalDate logDate;
    @Schema(description = "Hours worked (max 3 per entry)")
    private BigDecimal hours;
    @Schema(description = "Description of work done")
    private String description;
    @Schema(description = "Whether the entry is approved (set by server)", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean approved;
}
