package com.webtrak.employee.repository;

import com.webtrak.employee.entity.TimeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimeLogRepository extends JpaRepository<TimeLog, Long> {

    List<TimeLog> findByEmployeeId(Long employeeId);

    Optional<TimeLog> findByEmployeeIdAndLogDate(Long employeeId, LocalDate logDate);
}
