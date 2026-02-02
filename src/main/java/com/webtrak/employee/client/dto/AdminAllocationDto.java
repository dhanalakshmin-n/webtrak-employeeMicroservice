package com.webtrak.employee.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Allocation summary from admin-service (for manager's team members).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminAllocationDto {

    private Long id;
    private Long projectId;
    private Long userId;
    private String role;
    private LocalDate startDate;
    private LocalDate endDate;
}
