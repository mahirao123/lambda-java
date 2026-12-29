package com.springboot.scm.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.springboot.scm.entities.AnchorAssignment;

public interface AnchorAssignmentRepository extends JpaRepository<AnchorAssignment, Long> {
	
    List<AnchorAssignment> findByAnchor_EmployeeIdOrderByAssignedAtDesc(String employeeId);
    
    Optional<AnchorAssignment> findByIdAndAnchor_EmployeeId(Long id, String employeeId);
    
    long countByAnchor_EmployeeId(String employeeId);
    
    long countByAnchor_EmployeeIdAndStatusIgnoreCase(String employeeId, String status);
}
