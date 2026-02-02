package com.webtrak.employee.controller;

import com.webtrak.employee.dto.TimeLogCreateRequest;
import com.webtrak.employee.dto.TimeLogDto;
import com.webtrak.employee.security.CurrentUser;
import com.webtrak.employee.service.TimeLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Time logging. EMPLOYEE: CRUD only own. HR/ADMIN: read-only. All actions use caller's JWT.
 */
@RestController
@RequestMapping("/api/time-log")
@RequiredArgsConstructor
public class TimeLogController {

    private final TimeLogService timeLogService;

    private static String bearerToken(HttpServletRequest request) {
        Object token = request.getAttribute("JWT_TOKEN");
        return token != null ? token.toString() : null;
    }

    /** EMPLOYEE only. Create time log for caller (JWT userId). Allowed only if allocated to at least one project. */
    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<TimeLogDto> create(@Valid @RequestBody TimeLogCreateRequest request, HttpServletRequest httpRequest) {
        long callerUserId = CurrentUser.requireUserId();
        TimeLogDto dto = TimeLogDto.builder()
                .logDate(request.getLogDate())
                .hours(request.getHours())
                .description(request.getDescription())
                .build();
        dto = timeLogService.create(callerUserId, dto, bearerToken(httpRequest));
        return ResponseEntity.ok(dto);
    }

    /** EMPLOYEE: own only. HR/ADMIN: read any. */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYEE') or hasRole('HR') or hasRole('ADMIN')")
    public ResponseEntity<TimeLogDto> getById(@PathVariable Long id) {
        Long callerUserId = CurrentUser.getUserId().orElse(null);
        boolean isEmployee = CurrentUser.hasRole("EMPLOYEE");
        TimeLogDto dto = timeLogService.getById(id, callerUserId, isEmployee);
        return ResponseEntity.ok(dto);
    }

    /** EMPLOYEE: list own only. HR/ADMIN: list by userId (or all). */
    @GetMapping
    @PreAuthorize("hasRole('EMPLOYEE') or hasRole('HR') or hasRole('ADMIN')")
    public ResponseEntity<List<TimeLogDto>> list(
            @RequestParam(value = "userId", required = false) Long userId
    ) {
        long callerUserId = CurrentUser.requireUserId();
        boolean isEmployee = CurrentUser.hasRole("EMPLOYEE");
        List<TimeLogDto> list = timeLogService.list(callerUserId, isEmployee, userId);
        return ResponseEntity.ok(list);
    }
}
