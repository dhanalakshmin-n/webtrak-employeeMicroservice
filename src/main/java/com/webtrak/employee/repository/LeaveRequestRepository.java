package com.webtrak.employee.repository;

import com.webtrak.employee.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployeeId(Long employeeId);

    List<LeaveRequest> findByEmployee_UserIdIn(java.util.List<Long> userIds);

    List<LeaveRequest> findByEmployee_UserIdInAndStatusIn(java.util.List<Long> userIds, java.util.List<String> statuses);

    List<LeaveRequest> findByStatus(String status);

    List<LeaveRequest> findByStatusAndCreatedAtBefore(String status, java.time.Instant createdAtBefore);
}
