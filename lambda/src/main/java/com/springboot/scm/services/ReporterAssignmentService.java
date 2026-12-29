
package com.springboot.scm.services;

import java.util.List;

import com.springboot.scm.entities.ReporterAssignment;

public interface ReporterAssignmentService {

    ReporterAssignment createAssignment(
            ReporterAssignment assignment);

    ReporterAssignment getAssignment(Long id);

    List<ReporterAssignment> getAllAssignments();

    List<ReporterAssignment> getManagerAssignments(String managerId);

    List<ReporterAssignment> getReporterAssignments(String reporterId);

    ReporterAssignment updateAssignment(
    		Long id, ReporterAssignment updated);

    void deleteAssignment(Long id);

    ReporterAssignment updateStatus(Long id, String status);

    ReporterAssignment submitAssignment(
            Long id, String content, String url);

    ReporterAssignment reviewAssignment(
            Long id, String status, String remarks);

    long countAll();

    long countByStatus(String status);

    long countByReporter(String reporterId);

    long countByReporterAndStatus(String reporterId, String status);
}
