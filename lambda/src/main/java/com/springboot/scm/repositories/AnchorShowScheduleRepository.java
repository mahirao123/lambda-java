package com.springboot.scm.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.springboot.scm.entities.AnchorShowSchedule;

public interface AnchorShowScheduleRepository extends JpaRepository<AnchorShowSchedule, Long> {
    List<AnchorShowSchedule> findByAnchor_EmployeeIdAndShowDateGreaterThanEqualOrderByShowDateAscShowTimeAsc(
            String employeeId, LocalDate date);
    List<AnchorShowSchedule> findByAnchor_EmployeeIdOrderByShowDateDescShowTimeDesc(String employeeId);
    long countByAnchor_EmployeeIdAndShowDate(String employeeId, LocalDate date);
}
