package com.webtrak.employee.service;

import java.time.Instant;

/**
 * Notifies when leave status changes (e.g. via WebSocket).
 * Implemented by WebSocket config to send to /topic/leave/{userId}.
 */
public interface LeaveStatusNotifier {

    /**
     * Notify the employee (owner of the leave) of a status change.
     * @param leaveId leave request id
     * @param employeeUserId employee's user id (for topic /topic/leave/{employeeUserId})
     * @param newStatus new status
     * @param updatedAt when the status was updated
     */
    void notifyStatusChange(Long leaveId, Long employeeUserId, String newStatus, Instant updatedAt);
}
