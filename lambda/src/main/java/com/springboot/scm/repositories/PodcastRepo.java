package com.springboot.scm.repositories;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.scm.entities.Podcast;

@Repository
public interface PodcastRepo  extends JpaRepository<Podcast,Long>{
	
//	Page<Podcast> findByHostNameIgnoreCaseOrGuestNameIgnoreCaseOrDateOrEnableIgnoreCaseOrderByDateDesc
//    (String hostName,String guestName, Date date,String status,Pageable pageable);
	
    // Employee: assigned podcasts
    List<Podcast> findByAssignedEmployee_EmployeeIdOrderByCreatedAtDesc(
            String employeeId);

    Page<Podcast> findByAssignedEmployee_EmployeeIdOrderByCreatedAtDesc(
            String employeeId, Pageable pageable);

    Optional<Podcast> findByIdAndAssignedEmployee_EmployeeId(
            Long id, String employeeId);

    // Manager: podcasts assigned by this manager
    List<Podcast> findByAssignedBy_EmployeeIdOrderByCreatedAtDesc(
            String managerId);

    Optional<Podcast> findByIdAndAssignedBy_EmployeeId(
            Long id, String managerId);

    // Manager dashboard counts
    long countByAssignedBy_EmployeeId(String managerId);

    long countByAssignedBy_EmployeeIdAndStatusIgnoreCase(
            String managerId, String status);

    // Employee dashboard counts
    long countByAssignedEmployee_EmployeeId(String employeeId);

    long countByAssignedEmployee_EmployeeIdAndStatusIgnoreCase(
            String employeeId, String status);

    // Manager: filter by employee
    List<Podcast> findByAssignedBy_EmployeeIdAndAssignedEmployee_EmployeeIdOrderByCreatedAtDesc(
            String managerId, String employeeId);
    
    @Query("""
    	    SELECT p FROM Podcast p
    	    WHERE
    	        (:hostName IS NULL OR :hostName = ''
    	         OR LOWER(p.assignedEmployee.name)
    	         LIKE LOWER(CONCAT('%', :hostName, '%')))
    	    AND
    	        (:guestName IS NULL OR :guestName = ''
    	         OR LOWER(p.guestName)
    	         LIKE LOWER(CONCAT('%', :guestName, '%')))
    	    AND
    	        (:date IS NULL OR p.date = :date)
    	    AND
    	        (:status IS NULL OR :status = ''
    	         OR LOWER(p.status) = LOWER(:status))
    	    """)
    	Page<Podcast> searchPodcasts(
    	        @Param("hostName") String hostName,
    	        @Param("guestName") String guestName,
    	        @Param("date") LocalDate date,
    	        @Param("status") String status,
    	        Pageable pageable
    	);
}
