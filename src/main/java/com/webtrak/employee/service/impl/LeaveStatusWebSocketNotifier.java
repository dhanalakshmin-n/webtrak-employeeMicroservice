package com.webtrak.employee.service.impl;

import com.webtrak.employee.service.LeaveStatusNotifier;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

/**
 * Sends leave status updates to /topic/leave/{userId}. Payload: leaveId, newStatus, updatedAt.
 */
@Component("leaveStatusWebSocketNotifier")
@RequiredArgsConstructor
public class LeaveStatusWebSocketNotifier implements LeaveStatusNotifier {

    private static final String TOPIC_PREFIX = "/topic/leave/";

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void notifyStatusChange(Long leaveId, Long employeeUserId, String newStatus, Instant updatedAt) {
        if (employeeUserId == null) return;
        String destination = TOPIC_PREFIX + employeeUserId;
        Map<String, Object> payload = Map.of(
                "leaveId", leaveId,
                "newStatus", newStatus,
                "updatedAt", updatedAt != null ? updatedAt.toString() : ""
        );
        messagingTemplate.convertAndSend(destination, payload);
    }
}
