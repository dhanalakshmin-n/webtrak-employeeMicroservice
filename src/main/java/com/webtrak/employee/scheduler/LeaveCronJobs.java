package com.webtrak.employee.scheduler;

import com.webtrak.employee.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Cron: auto-approve MANAGER step for leave pending > 2 minutes.
 * Cron: add 3 days leave for every employee on 1st of each month at 12 AM.
 */
@Component
@RequiredArgsConstructor
public class LeaveCronJobs {

    private final LeaveService leaveService;

    @Scheduled(fixedDelayString = "${leave.auto-approve.interval-ms:60000}")
    public void autoApproveManagerStep() {
        leaveService.autoApproveManagerStep();
    }

    /** 1st of every month at 00:00 (12 AM). */
    @Scheduled(cron = "${leave.monthly-cron:0 0 0 1 * ?}")
    public void addMonthlyLeaveForAll() {
        leaveService.addMonthlyLeaveForAll();
    }
}
