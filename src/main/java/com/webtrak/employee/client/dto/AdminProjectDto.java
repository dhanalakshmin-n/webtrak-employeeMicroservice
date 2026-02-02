package com.webtrak.employee.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Project summary from admin-service (for managed-by-me and project checks).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminProjectDto {

    private Long id;
    private String name;
    private Long managerUserId;
}
