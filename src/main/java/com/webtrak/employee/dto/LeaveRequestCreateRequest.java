package com.webtrak.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request body for POST /api/leave. Only these fields are sent; id, employeeId, status are set by the server.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to apply for leave. Interns cannot apply.")
public class LeaveRequestCreateRequest {

    @NotNull(message = "startDate is required")
    @Schema(description = "Leave start date", example = "2026-02-10", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate startDate;

    @NotNull(message = "endDate is required")
    @Schema(description = "Leave end date", example = "2026-02-12", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate endDate;

    @Schema(description = "Reason for leave", example = "Personal leave")
    private String reason;
}
