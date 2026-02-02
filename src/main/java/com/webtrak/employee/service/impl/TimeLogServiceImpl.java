package com.webtrak.employee.service.impl;

import com.webtrak.employee.client.AdminServiceClient;
import com.webtrak.employee.client.dto.AdminAllocationDto;
import com.webtrak.employee.dto.TimeLogDto;
import com.webtrak.employee.entity.Employee;
import com.webtrak.employee.entity.TimeLog;
import com.webtrak.employee.exception.BusinessException;
import com.webtrak.employee.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import com.webtrak.employee.repository.EmployeeRepository;
import com.webtrak.employee.repository.TimeLogRepository;
import com.webtrak.employee.service.TimeLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Time log: max 3 hours per entry, one per day per employee; no edit after approval.
 */
@Service
@RequiredArgsConstructor
public class TimeLogServiceImpl implements TimeLogService {

    private static final BigDecimal MAX_HOURS = new BigDecimal("3");

    private final TimeLogRepository timeLogRepository;
    private final EmployeeRepository employeeRepository;
    private final AdminServiceClient adminServiceClient;

    @Override
    @Transactional
    public TimeLogDto create(Long userId, TimeLogDto request, String bearerToken) {
        Employee employee = employeeRepository.findByUserId(userId)
                .orElseGet(() -> employeeRepository.save(Employee.builder().userId(userId).build()));

        List<AdminAllocationDto> allocations = adminServiceClient.getAllocationsByUser(userId, bearerToken);
        LocalDate today = LocalDate.now();
        boolean hasActiveAllocation = allocations != null && allocations.stream().anyMatch(a ->
                a.getStartDate() != null && !a.getStartDate().isAfter(today)
                        && (a.getEndDate() == null || !a.getEndDate().isBefore(today)));
        if (!hasActiveAllocation) {
            throw new BusinessException("You can create time logs only when allocated to at least one project. You have no active project allocation.");
        }

        if (request.getHours() == null || request.getHours().compareTo(MAX_HOURS) > 0) {
            throw new BusinessException("Hours must be at most 3 per entry.");
        }
        if (request.getLogDate() == null) {
            throw new BusinessException("logDate is required.");
        }
        if (timeLogRepository.findByEmployeeIdAndLogDate(employee.getId(), request.getLogDate()).isPresent()) {
            throw new BusinessException("You already have a time log for " + request.getLogDate() + ". Only one entry per day allowed.");
        }

        TimeLog entity = TimeLog.builder()
                .employee(employee)
                .logDate(request.getLogDate())
                .hours(request.getHours())
                .description(request.getDescription())
                .approved(false)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        entity = timeLogRepository.save(entity);
        return toDto(entity);
    }

    @Override
    public TimeLogDto getById(Long id, Long callerUserId, boolean isEmployee) {
        TimeLog entity = timeLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Time log not found with id: " + id));
        if (isEmployee && (callerUserId == null || !entity.getEmployee().getUserId().equals(callerUserId))) {
            throw new AccessDeniedException("You can view only your own time logs.");
        }
        return toDto(entity);
    }

    @Override
    public List<TimeLogDto> getByEmployee(Long userId) {
        Employee employee = employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found for user id: " + userId));
        return timeLogRepository.findByEmployeeId(employee.getId()).stream()
                .map(TimeLogServiceImpl::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<TimeLogDto> list(Long callerUserId, boolean isEmployee, Long userId) {
        if (isEmployee) {
            return getByEmployee(callerUserId);
        }
        if (userId != null) {
            return getByEmployee(userId);
        }
        return timeLogRepository.findAll().stream()
                .map(TimeLogServiceImpl::toDto)
                .collect(Collectors.toList());
    }

    private static TimeLogDto toDto(TimeLog e) {
        return TimeLogDto.builder()
                .id(e.getId())
                .employeeId(e.getEmployee().getId())
                .logDate(e.getLogDate())
                .hours(e.getHours())
                .description(e.getDescription())
                .approved(Boolean.TRUE.equals(e.getApproved()))
                .build();
    }
}
