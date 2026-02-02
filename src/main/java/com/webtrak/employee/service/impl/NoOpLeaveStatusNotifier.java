package com.webtrak.employee.service.impl;

import com.webtrak.employee.service.LeaveStatusNotifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * No-op notifier when WebSocket notifier is not active.
 */
@Component
@ConditionalOnMissingBean(name = "leaveStatusWebSocketNotifier")
public class NoOpLeaveStatusNotifier implements LeaveStatusNotifier {

    @Override
    public void notifyStatusChange(Long leaveId, Long employeeUserId, String newStatus, Instant updatedAt) {
        // no-op
    }
}
