package com.springboot.scm.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.springboot.scm.entities.AnchorRecording;

public interface AnchorRecordingRepository extends JpaRepository<AnchorRecording, Long> {
    List<AnchorRecording> findByAnchor_EmployeeIdOrderByRecordedAtDesc(String employeeId);
    Optional<AnchorRecording> findByIdAndAnchor_EmployeeId(Long id, String employeeId);
    long countByAnchor_EmployeeId(String employeeId);
    long countByAnchor_EmployeeIdAndStatusIgnoreCase(String employeeId, String status);
}
