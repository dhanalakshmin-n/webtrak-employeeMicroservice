package com.webtrak.employee.service.impl;

import com.webtrak.employee.client.AdminServiceClient;
import com.webtrak.employee.client.dto.AdminAllocationDto;
import com.webtrak.employee.client.dto.AdminProjectDto;
import com.webtrak.employee.dto.LeaveBalanceDto;
import com.webtrak.employee.dto.LeaveRequestDto;
import com.webtrak.employee.entity.*;
import com.webtrak.employee.exception.BusinessException;
import com.webtrak.employee.exception.ResourceNotFoundException;
import com.webtrak.employee.repository.*;
import com.webtrak.employee.service.LeaveService;
import com.webtrak.employee.service.LeaveStatusNotifier;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Leave: two-step approval (Manager then HR). Balance limit -3 days.
 */
@Service
@RequiredArgsConstructor
public class LeaveServiceImpl implements LeaveService {

    private static final BigDecimal BALANCE_LIMIT = new BigDecimal("-3");

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final AdminServiceClient adminServiceClient;
    private final LeaveStatusNotifier leaveStatusNotifier;

    @Override
    @Transactional
    public LeaveRequestDto apply(Long userId, LeaveRequestDto request) {
        Employee employee = employeeRepository.findByUserId(userId)
                .orElseGet(() -> employeeRepository.save(Employee.builder().userId(userId).build()));

        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new BusinessException("Start date and end date are required.");
        }
        if (!request.getEndDate().isAfter(request.getStartDate()) && !request.getEndDate().equals(request.getStartDate())) {
            throw new BusinessException("End date must be on or after start date.");
        }
        int year = request.getStartDate().getYear();
        LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndYear(employee.getId(), year)
                .orElseGet(() -> leaveBalanceRepository.save(LeaveBalance.builder()
                        .employee(employee)
                        .year(year)
                        .balanceDays(BigDecimal.ZERO)
                        .build()));
        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        if (balance.getBalanceDays().subtract(BigDecimal.valueOf(days)).compareTo(BALANCE_LIMIT) < 0) {
            throw new BusinessException("Leave balance would go below -3 days. Balance limit -3.");
        }

        LeaveRequest entity = LeaveRequest.builder()
                .employee(employee)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .reason(request.getReason())
                .status(LeaveStatus.PENDING_MANAGER)
                .build();
        entity = leaveRequestRepository.save(entity);
        return toDto(entity);
    }

    @Override
    public LeaveRequestDto getById(Long id, Long callerUserId, boolean isEmployee, boolean isManager, boolean isHr, boolean isAdmin, String bearerToken) {
        LeaveRequest entity = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
        long employeeUserId = entity.getEmployee().getUserId();

        if (isEmployee) {
            if (!Objects.equals(employeeUserId, callerUserId)) {
                throw new AccessDeniedException("You can view only your own leave requests.");
            }
        } else if (isManager) {
            if (!isEmployeeInManagedProjects(employeeUserId, bearerToken)) {
                throw new AccessDeniedException("You can view leave only for employees in projects you manage.");
            }
        } else if (!isHr && !isAdmin) {
            throw new AccessDeniedException("Access denied.");
        }
        return toDto(entity);
    }

    @Override
    public List<LeaveRequestDto> getByEmployee(Long employeeUserId, Long callerUserId, boolean isEmployee, boolean isManager, boolean isHr, boolean isAdmin, String bearerToken) {
        if (isEmployee) {
            if (!Objects.equals(employeeUserId, callerUserId)) {
                throw new AccessDeniedException("You can list only your own leave requests.");
            }
        } else if (isManager) {
            if (!isEmployeeInManagedProjects(employeeUserId, bearerToken)) {
                throw new AccessDeniedException("You can list leave only for employees in projects you manage.");
            }
        } else if (!isHr && !isAdmin) {
            throw new AccessDeniedException("Access denied.");
        }

        Employee employee = employeeRepository.findByUserId(employeeUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found for user id: " + employeeUserId));
        List<LeaveRequest> list = leaveRequestRepository.findByEmployeeId(employee.getId());
        return list.stream().map(this::toDto).toList();
    }

    @Override
    public List<LeaveRequestDto> listForManager(Long callerUserId, String bearerToken) {
        List<AdminProjectDto> projects = adminServiceClient.getProjectsManagedByMe(bearerToken);
        if (projects == null || projects.isEmpty()) {
            return List.of();
        }
        Set<Long> userIds = new HashSet<>();
        for (AdminProjectDto p : projects) {
            List<AdminAllocationDto> allocations = adminServiceClient.getAllocationsByProject(p.getId(), bearerToken);
            if (allocations != null) {
                allocations.stream().map(AdminAllocationDto::getUserId).filter(Objects::nonNull).forEach(userIds::add);
            }
        }
        if (userIds.isEmpty()) {
            return List.of();
        }
        List<LeaveRequest> list = leaveRequestRepository.findByEmployee_UserIdIn(new ArrayList<>(userIds));
        return list.stream().map(this::toDto).toList();
    }

    @Override
    public List<LeaveRequestDto> listForHr() {
        List<LeaveRequest> list = leaveRequestRepository.findByStatus(LeaveStatus.PENDING_HR);
        return list.stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public LeaveRequestDto managerApprove(Long leaveId, Long callerUserId, String bearerToken) {
        LeaveRequest entity = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + leaveId));
        if (!LeaveStatus.PENDING_MANAGER.equals(entity.getStatus())) {
            throw new BusinessException("Leave is not pending manager approval.");
        }
        long employeeUserId = entity.getEmployee().getUserId();
        if (!isEmployeeInManagedProjects(employeeUserId, bearerToken)) {
            throw new AccessDeniedException("You can approve leave only for employees in projects you manage.");
        }
        entity.setStatus(LeaveStatus.PENDING_HR);
        entity.setManagerApprovedAt(Instant.now());
        entity = leaveRequestRepository.save(entity);
        leaveStatusNotifier.notifyStatusChange(entity.getId(), employeeUserId, entity.getStatus(), entity.getUpdatedAt());
        return toDto(entity);
    }

    @Override
    @Transactional
    public LeaveRequestDto managerReject(Long leaveId, Long callerUserId, String bearerToken) {
        LeaveRequest entity = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + leaveId));
        if (!LeaveStatus.PENDING_MANAGER.equals(entity.getStatus())) {
            throw new BusinessException("Leave is not pending manager approval.");
        }
        long employeeUserId = entity.getEmployee().getUserId();
        if (!isEmployeeInManagedProjects(employeeUserId, bearerToken)) {
            throw new AccessDeniedException("You can reject leave only for employees in projects you manage.");
        }
        entity.setStatus(LeaveStatus.REJECTED);
        entity = leaveRequestRepository.save(entity);
        leaveStatusNotifier.notifyStatusChange(entity.getId(), employeeUserId, entity.getStatus(), entity.getUpdatedAt());
        return toDto(entity);
    }

    @Override
    @Transactional
    public LeaveRequestDto hrApprove(Long leaveId, Long callerUserId) {
        LeaveRequest entity = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + leaveId));
        if (!LeaveStatus.PENDING_HR.equals(entity.getStatus())) {
            throw new BusinessException("Leave is not pending HR approval.");
        }
        entity.setStatus(LeaveStatus.APPROVED);
        entity.setHrApprovedAt(Instant.now());
        entity = leaveRequestRepository.save(entity);
        long employeeUserId = entity.getEmployee().getUserId();
        leaveStatusNotifier.notifyStatusChange(entity.getId(), employeeUserId, entity.getStatus(), entity.getUpdatedAt());

        int year = entity.getStartDate().getYear();
        long days = ChronoUnit.DAYS.between(entity.getStartDate(), entity.getEndDate()) + 1;
        Employee emp = entity.getEmployee();
        LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndYear(emp.getId(), year)
                .orElseGet(() -> leaveBalanceRepository.save(LeaveBalance.builder()
                        .employee(emp)
                        .year(year)
                        .balanceDays(BigDecimal.ZERO)
                        .build()));
        balance.setBalanceDays(balance.getBalanceDays().subtract(BigDecimal.valueOf(days)));
        leaveBalanceRepository.save(balance);

        return toDto(entity);
    }

    @Override
    @Transactional
    public LeaveRequestDto hrReject(Long leaveId, Long callerUserId) {
        LeaveRequest entity = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + leaveId));
        if (!LeaveStatus.PENDING_HR.equals(entity.getStatus())) {
            throw new BusinessException("Leave is not pending HR approval.");
        }
        entity.setStatus(LeaveStatus.REJECTED);
        entity = leaveRequestRepository.save(entity);
        long employeeUserId = entity.getEmployee().getUserId();
        leaveStatusNotifier.notifyStatusChange(entity.getId(), employeeUserId, entity.getStatus(), entity.getUpdatedAt());
        return toDto(entity);
    }

    @Override
    @Transactional
    public void autoApproveManagerStep() {
        Instant cutoff = Instant.now().minus(2, java.time.temporal.ChronoUnit.MINUTES);
        List<LeaveRequest> list = leaveRequestRepository.findByStatusAndCreatedAtBefore(LeaveStatus.PENDING_MANAGER, cutoff);
        for (LeaveRequest entity : list) {
            entity.setStatus(LeaveStatus.PENDING_HR);
            entity.setManagerApprovedAt(Instant.now());
            leaveRequestRepository.save(entity);
            long employeeUserId = entity.getEmployee().getUserId();
            leaveStatusNotifier.notifyStatusChange(entity.getId(), employeeUserId, entity.getStatus(), entity.getUpdatedAt());
        }
    }

    @Override
    public LeaveBalanceDto getBalance(Long userId) {
        Employee employee = employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found for user id: " + userId));
        int year = LocalDate.now().getYear();
        LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndYear(employee.getId(), year)
                .orElseGet(() -> leaveBalanceRepository.save(LeaveBalance.builder()
                        .employee(employee)
                        .year(year)
                        .balanceDays(BigDecimal.ZERO)
                        .build()));
        return LeaveBalanceDto.builder()
                .year(balance.getYear())
                .balanceDays(balance.getBalanceDays())
                .build();
    }

    @Override
    @Transactional
    public void addMonthlyLeaveForAll() {
        int year = LocalDate.now().getYear();
        BigDecimal three = new BigDecimal("3");
        List<Employee> employees = employeeRepository.findAll();
        for (Employee emp : employees) {
            LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndYear(emp.getId(), year)
                    .orElseGet(() -> leaveBalanceRepository.save(LeaveBalance.builder()
                            .employee(emp)
                            .year(year)
                            .balanceDays(BigDecimal.ZERO)
                            .build()));
            balance.setBalanceDays(balance.getBalanceDays().add(three));
            leaveBalanceRepository.save(balance);
        }
    }

    private boolean isEmployeeInManagedProjects(Long employeeUserId, String bearerToken) {
        List<AdminProjectDto> projects = adminServiceClient.getProjectsManagedByMe(bearerToken);
        if (projects == null || projects.isEmpty()) return false;
        for (AdminProjectDto p : projects) {
            List<AdminAllocationDto> allocations = adminServiceClient.getAllocationsByProject(p.getId(), bearerToken);
            if (allocations != null && allocations.stream().anyMatch(a -> employeeUserId.equals(a.getUserId()))) {
                return true;
            }
        }
        return false;
    }

    private LeaveRequestDto toDto(LeaveRequest e) {
        return LeaveRequestDto.builder()
                .id(e.getId())
                .employeeId(e.getEmployee().getId())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .reason(e.getReason())
                .status(e.getStatus())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
