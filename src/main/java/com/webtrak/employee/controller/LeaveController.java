package com.webtrak.employee.controller;

import com.webtrak.employee.dto.LeaveBalanceDto;
import com.webtrak.employee.dto.LeaveRequestCreateRequest;
import com.webtrak.employee.dto.LeaveRequestDto;
import com.webtrak.employee.security.CurrentUser;
import com.webtrak.employee.service.LeaveService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Leave: EMPLOYEE CRUD own; MANAGER view/approve/reject for managed team; HR view PENDING_HR and final approve/reject; ADMIN read-only.
 */
@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    private static String bearerToken(HttpServletRequest request) {
        Object token = request.getAttribute("JWT_TOKEN");
        return token != null ? token.toString() : null;
    }

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<LeaveRequestDto> apply(
            @Valid @RequestBody LeaveRequestCreateRequest request
    ) {
        long callerUserId = CurrentUser.requireUserId();
        LeaveRequestDto dto = LeaveRequestDto.builder()
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .reason(request.getReason())
                .build();
        dto = leaveService.apply(callerUserId, dto);
        return ResponseEntity.ok(dto);
    }

    /** EMPLOYEE only. Get own leave balance for current year (remaining days). Declared before /{id} to avoid "balance" as id. */
    @GetMapping("/balance")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<LeaveBalanceDto> getBalance() {
        long callerUserId = CurrentUser.requireUserId();
        LeaveBalanceDto dto = leaveService.getBalance(callerUserId);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYEE') or hasRole('MANAGER') or hasRole('HR') or hasRole('ADMIN')")
    public ResponseEntity<LeaveRequestDto> getById(@PathVariable Long id, HttpServletRequest request) {
        Long callerUserId = CurrentUser.getUserId().orElseThrow(() -> new SecurityException("Not authenticated"));
        LeaveRequestDto dto = leaveService.getById(id, callerUserId,
                CurrentUser.hasRole("EMPLOYEE"), CurrentUser.hasRole("MANAGER"),
                CurrentUser.hasRole("HR"), CurrentUser.hasRole("ADMIN"),
                bearerToken(request));
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @PreAuthorize("hasRole('EMPLOYEE') or hasRole('MANAGER') or hasRole('HR') or hasRole('ADMIN')")
    public ResponseEntity<List<LeaveRequestDto>> list(
            @RequestParam(value = "userId", required = false) Long userId,
            HttpServletRequest request
    ) {
        long callerUserId = CurrentUser.requireUserId();
        long targetUserId = userId != null ? userId : callerUserId;
        List<LeaveRequestDto> list = leaveService.getByEmployee(targetUserId, callerUserId,
                CurrentUser.hasRole("EMPLOYEE"), CurrentUser.hasRole("MANAGER"),
                CurrentUser.hasRole("HR"), CurrentUser.hasRole("ADMIN"),
                bearerToken(request));
        return ResponseEntity.ok(list);
    }

    @GetMapping("/manager")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<LeaveRequestDto>> listForManager(HttpServletRequest request) {
        long callerUserId = CurrentUser.requireUserId();
        List<LeaveRequestDto> list = leaveService.listForManager(callerUserId, bearerToken(request));
        return ResponseEntity.ok(list);
    }

    @GetMapping("/hr")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<List<LeaveRequestDto>> listForHr() {
        List<LeaveRequestDto> list = leaveService.listForHr();
        return ResponseEntity.ok(list);
    }

    @PostMapping("/{id}/manager-approve")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<LeaveRequestDto> managerApprove(@PathVariable Long id, HttpServletRequest request) {
        long callerUserId = CurrentUser.requireUserId();
        LeaveRequestDto dto = leaveService.managerApprove(id, callerUserId, bearerToken(request));
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{id}/manager-reject")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<LeaveRequestDto> managerReject(@PathVariable Long id, HttpServletRequest request) {
        long callerUserId = CurrentUser.requireUserId();
        LeaveRequestDto dto = leaveService.managerReject(id, callerUserId, bearerToken(request));
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{id}/hr-approve")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<LeaveRequestDto> hrApprove(@PathVariable Long id) {
        long callerUserId = CurrentUser.requireUserId();
        LeaveRequestDto dto = leaveService.hrApprove(id, callerUserId);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{id}/hr-reject")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<LeaveRequestDto> hrReject(@PathVariable Long id) {
        long callerUserId = CurrentUser.requireUserId();
        LeaveRequestDto dto = leaveService.hrReject(id, callerUserId);
        return ResponseEntity.ok(dto);
    }
}
