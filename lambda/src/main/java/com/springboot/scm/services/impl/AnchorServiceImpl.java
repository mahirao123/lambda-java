package com.springboot.scm.services.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.entities.AnchorAssignment;
import com.springboot.scm.entities.AnchorRecording;
import com.springboot.scm.entities.AnchorShowSchedule;
import com.springboot.scm.repositories.AnchorAssignmentRepository;
import com.springboot.scm.repositories.AnchorRecordingRepository;
import com.springboot.scm.repositories.AnchorShowScheduleRepository;
import com.springboot.scm.services.AnchorService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnchorServiceImpl implements AnchorService{
	
	@Autowired
    private  AnchorAssignmentRepository assignmentRepository;
	
	@Autowired
    private  AnchorShowScheduleRepository scheduleRepository;
	
	@Autowired
    private  AnchorRecordingRepository recordingRepository;

	@Override
    public List<AnchorAssignment> getAssignments(String employeeId) {
        return assignmentRepository.findByAnchor_EmployeeIdOrderByAssignedAtDesc(employeeId);
    }
	
	
	@Override
    public AnchorAssignment getAssignment(Long id, String employeeId) {
        return assignmentRepository.findByIdAndAnchor_EmployeeId(id, employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found."));
    }
    public List<AnchorShowSchedule> getUpcomingShows(String employeeId) {
        return scheduleRepository.findByAnchor_EmployeeIdAndShowDateGreaterThanEqualOrderByShowDateAscShowTimeAsc(
                employeeId, LocalDate.now());
    }
    
    @Override
    public List<AnchorShowSchedule> getAllShows(String employeeId) {
        return scheduleRepository.findByAnchor_EmployeeIdOrderByShowDateDescShowTimeDesc(employeeId);
    }
    
    @Override
    public List<AnchorRecording> getRecordings(String employeeId) {
        return recordingRepository.findByAnchor_EmployeeIdOrderByRecordedAtDesc(employeeId);
    }
    
    @Override
    public AnchorRecording getRecording(Long id, String employeeId) {
        return recordingRepository.findByIdAndAnchor_EmployeeId(id, employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Recording not found."));
    }
    
    @Override
    public long countAssignments(String id) { 
    	
    	return assignmentRepository.countByAnchor_EmployeeId(id); }
    
    @Override
    public long countPendingAssignments(String id) {
        return assignmentRepository.countByAnchor_EmployeeIdAndStatusIgnoreCase(id, "ASSIGNED")
             + assignmentRepository.countByAnchor_EmployeeIdAndStatusIgnoreCase(id, "IN_PROGRESS");
    }
    @Override
    public long countTodayShows(String id) {
        return scheduleRepository.countByAnchor_EmployeeIdAndShowDate(id, LocalDate.now());
    }
    
    @Override
    public long countRecordings(String id) { 
    	
    	return recordingRepository.countByAnchor_EmployeeId(id); 
    	}
    
    @Override
    public long countPendingRecordings(String id) {
        return recordingRepository.countByAnchor_EmployeeIdAndStatusIgnoreCase(id, "SUBMITTED")
             + recordingRepository.countByAnchor_EmployeeIdAndStatusIgnoreCase(id, "UNDER_REVIEW");
    }

    @Transactional
    @Override
    public AnchorRecording submitRecording(EmployeeDetails anchor, Long assignmentId,
                                           String title, String videoUrl, String remarks) {
        AnchorRecording recording = new AnchorRecording();
        recording.setAnchor(anchor);
        recording.setTitle(title);
        recording.setVideoUrl(videoUrl);
        recording.setRemarks(remarks);
        recording.setStatus("SUBMITTED");
        recording.setSubmittedAt(LocalDateTime.now());
        if (assignmentId != null) {
            recording.setAssignment(getAssignment(assignmentId, anchor.getEmployeeId()));
        }
        return recordingRepository.save(recording);
    }

    @Transactional
    @Override
    public void updateAssignmentStatus(Long id, String employeeId, String status) {
        if (!List.of("ASSIGNED", "IN_PROGRESS", "COMPLETED").contains(status)) {
            throw new IllegalArgumentException("Invalid assignment status.");
        }
        AnchorAssignment assignment = getAssignment(id, employeeId);
        assignment.setStatus(status);
        assignmentRepository.save(assignment);
    }

    
}
