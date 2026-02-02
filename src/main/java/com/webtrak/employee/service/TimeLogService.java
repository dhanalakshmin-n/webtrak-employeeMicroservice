package com.webtrak.employee.service;

import com.webtrak.employee.dto.TimeLogDto;

import java.util.List;

/**
 * Time logging. EMPLOYEE: CRUD only own. HR/ADMIN: read-only.
 */
public interface TimeLogService {

    /** EMPLOYEE only. Caller must be allocated to at least one project (checked via admin-service). */
    TimeLogDto create(Long userId, TimeLogDto request, String bearerToken);

    /** If isEmployee, caller may only view own (employee.userId == callerUserId). */
    TimeLogDto getById(Long id, Long callerUserId, boolean isEmployee);

    List<TimeLogDto> getByEmployee(Long userId);

    /** EMPLOYEE: list own. HR/ADMIN: list by userId if provided, else all. */
    List<TimeLogDto> list(Long callerUserId, boolean isEmployee, Long userId);
}
