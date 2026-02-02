package com.webtrak.employee.entity;

/**
 * Leave approval flow: PENDING_MANAGER → (manager/auto) → PENDING_HR → (HR) → APPROVED or REJECTED.
 */
public final class LeaveStatus {

    private LeaveStatus() {}

    public static final String PENDING_MANAGER = "PENDING_MANAGER";
    public static final String PENDING_HR = "PENDING_HR";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";
}
