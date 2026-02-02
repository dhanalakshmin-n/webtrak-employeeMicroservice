package com.webtrak.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Response DTO for leave request. Interns cannot apply.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Leave request (response). id, employeeId, status are set by the server.")
public class LeaveRequestDto {

    @Schema(description = "Leave request ID (set by server)", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
    @Schema(description = "Employee ID (set by server from X-User-Id)", accessMode = Schema.AccessMode.READ_ONLY)
    private Long employeeId;
    @Schema(description = "Leave start date")
    private LocalDate startDate;
    @Schema(description = "Leave end date")
    private LocalDate endDate;
    @Schema(description = "Reason for leave")
    private String reason;
    @Schema(description = "Status (PENDING_MANAGER, PENDING_HR, APPROVED, REJECTED)", accessMode = Schema.AccessMode.READ_ONLY)
    private String status;
    @Schema(description = "Last updated timestamp", accessMode = Schema.AccessMode.READ_ONLY)
    private Instant updatedAt;
}
