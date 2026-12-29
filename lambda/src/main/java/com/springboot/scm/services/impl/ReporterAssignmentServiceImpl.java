
package com.springboot.scm.services.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.ReporterAssignment;
import com.springboot.scm.repositories.ReporterAssignmentRepository;
import com.springboot.scm.services.ReporterAssignmentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ReporterAssignmentServiceImpl
        implements ReporterAssignmentService {

	@Autowired
    private  ReporterAssignmentRepository repository;

    @Override
    public ReporterAssignment createAssignment(
            ReporterAssignment assignment) {

        assignment.setStatus("ASSIGNED");

        return repository.save(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public ReporterAssignment getAssignment(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Assignment not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporterAssignment> getAllAssignments() {

        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporterAssignment> getManagerAssignments(
    		String managerId) {

        return repository.findByManagerId(managerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporterAssignment> getReporterAssignments(
    		String reporterId) {

        return repository.findByReporterId(reporterId);
    }

    @Override
    public ReporterAssignment updateAssignment(
            Long id, ReporterAssignment updated) {

        ReporterAssignment existing = getAssignment(id);

        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setAssignmentType(updated.getAssignmentType());
        existing.setLocation(updated.getLocation());
        existing.setDeadline(updated.getDeadline());
        existing.setPriority(updated.getPriority());
        existing.setInstructions(updated.getInstructions());
        existing.setReporter(updated.getReporter());

        return repository.save(existing);
    }

    @Override
    public void deleteAssignment(Long id) {

        repository.delete(getAssignment(id));
    }

    @Override
    public ReporterAssignment updateStatus(
            Long id, String status) {

        ReporterAssignment assignment = getAssignment(id);

        assignment.setStatus(status);

        if ("SUBMITTED".equals(status)) {
            assignment.setSubmittedAt(LocalDateTime.now());
        }

        if ("APPROVED".equals(status)
                || "REJECTED".equals(status)) {
            assignment.setReviewedAt(LocalDateTime.now());
        }

        return repository.save(assignment);
    }

    @Override
    public ReporterAssignment submitAssignment(
            Long id, String content, String url) {

        ReporterAssignment assignment = getAssignment(id);

        if (!"ASSIGNED".equals(assignment.getStatus())
                && !"IN_PROGRESS".equals(assignment.getStatus())
                && !"REJECTED".equals(assignment.getStatus())) {
            throw new IllegalStateException(
                    "This assignment cannot be submitted.");
        }

        assignment.setSubmittedContent(content);
        assignment.setSubmissionUrl(url);
        assignment.setSubmittedAt(LocalDateTime.now());
        assignment.setStatus("SUBMITTED");

        return repository.save(assignment);
    }

    @Override
    public ReporterAssignment reviewAssignment(
            Long id, String status, String remarks) {

        if (!"APPROVED".equals(status)
                && !"REJECTED".equals(status)) {
            throw new IllegalArgumentException(
                    "Invalid review status.");
        }

        ReporterAssignment assignment = getAssignment(id);

        if (!"SUBMITTED".equals(assignment.getStatus())) {
            throw new IllegalStateException(
                    "Only submitted assignments can be reviewed.");
        }

        assignment.setStatus(status);
        assignment.setManagerRemarks(remarks);
        assignment.setReviewedAt(LocalDateTime.now());

        return repository.save(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return repository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(String status) {
        return repository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByReporter(String reporterId) {
        return repository.countByReporterId(reporterId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByReporterAndStatus(
    		String reporterId, String status) {

        return repository.countByReporterIdAndStatus(
                reporterId, status);
    }
}
