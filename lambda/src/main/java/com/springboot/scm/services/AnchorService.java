package com.springboot.scm.services;


import java.util.List;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.entities.AnchorAssignment;
import com.springboot.scm.entities.AnchorRecording;
import com.springboot.scm.entities.AnchorShowSchedule;


public interface AnchorService {
	
	List<AnchorAssignment> getAssignments(String employeeId);
	
	AnchorAssignment getAssignment(Long id, String employeeId);
	
	List<AnchorShowSchedule> getUpcomingShows(String employeeId);
	
	List<AnchorShowSchedule> getAllShows(String employeeId);
	
	List<AnchorRecording> getRecordings(String employeeId);
	
	AnchorRecording getRecording(Long id, String employeeId);
	
	long countAssignments(String id);
	
	long countPendingAssignments(String id);
	
	long countTodayShows(String id);
	
	long countPendingRecordings(String id);
	
	long countRecordings(String id);
	
	AnchorRecording submitRecording(EmployeeDetails anchor, Long assignmentId,
            String title, String videoUrl, String remarks);
	
	void updateAssignmentStatus(Long id, String employeeId, String status);

}
