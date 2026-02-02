package com.webtrak.employee.service;

import com.webtrak.employee.dto.LeaveBalanceDto;
import com.webtrak.employee.dto.LeaveRequestDto;

import java.util.List;

/**
 * Leave management. Two-step approval: Manager then HR.
 * EMPLOYEE: CRUD own leave. MANAGER: view/approve/reject for managed team. HR: view PENDING_HR, final approve/reject.
 */
public interface LeaveService {

    LeaveRequestDto apply(Long userId, LeaveRequestDto request);

    LeaveRequestDto getById(Long id, Long callerUserId, boolean isEmployee, boolean isManager, boolean isHr, boolean isAdmin, String bearerToken);

    List<LeaveRequestDto> getByEmployee(Long employeeUserId, Long callerUserId, boolean isEmployee, boolean isManager, boolean isHr, boolean isAdmin, String bearerToken);

    List<LeaveRequestDto> listForManager(Long callerUserId, String bearerToken);

    List<LeaveRequestDto> listForHr();

    LeaveRequestDto managerApprove(Long leaveId, Long callerUserId, String bearerToken);

    LeaveRequestDto managerReject(Long leaveId, Long callerUserId, String bearerToken);

    LeaveRequestDto hrApprove(Long leaveId, Long callerUserId);

    LeaveRequestDto hrReject(Long leaveId, Long callerUserId);

    /** Cron: auto-approve MANAGER step for leave pending > 2 minutes. */
    void autoApproveManagerStep();

    /** EMPLOYEE: get own leave balance for current year. */
    LeaveBalanceDto getBalance(Long userId);

    /** Cron: add 3 days leave for every employee on 1st of each month at 12 AM. */
    void addMonthlyLeaveForAll();
}
