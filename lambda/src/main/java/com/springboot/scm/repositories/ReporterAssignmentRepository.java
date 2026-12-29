
package com.springboot.scm.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.springboot.scm.entities.ReporterAssignment;

public interface ReporterAssignmentRepository
        extends JpaRepository<ReporterAssignment, Long> {

    List<ReporterAssignment> findAllByOrderByCreatedAtDesc();

    @Query("""
        SELECT a FROM ReporterAssignment a
        WHERE a.reporter.employeeId = :employeeId
        ORDER BY a.createdAt DESC
    """)
    List<ReporterAssignment> findByReporterId(
            @Param("employeeId") String employeeId);

    @Query("""
        SELECT a FROM ReporterAssignment a
        WHERE a.assignedBy.employeeId = :employeeId
        ORDER BY a.createdAt DESC
    """)
    List<ReporterAssignment> findByManagerId(
            @Param("employeeId") String managerId);

    long countByStatus(String status);

    @Query("""
        SELECT COUNT(a) FROM ReporterAssignment a
        WHERE a.reporter.employeeId = :employeeId
    """)
    long countByReporterId(
            @Param("employeeId") String employeeId);

    @Query("""
        SELECT COUNT(a) FROM ReporterAssignment a
        WHERE a.reporter.employeeId = :employeeId
        AND a.status = :status
    """)
    long countByReporterIdAndStatus(
            @Param("employeeId") String employeeId,
            @Param("status") String status);
}
