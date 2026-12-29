
package com.springboot.scm.services;

import java.util.List;

import com.springboot.scm.entities.Interview;

public interface InterviewerDashboardService {

    // Dashboard
    List<Interview> getUpcomingInterviews(String employeeId);

    List<Interview> getCompletedInterviews(String employeeId);

    List<Interview> getPendingFeedback(String employeeId);

    long getTotalAssigned(String employeeId);

    long getUpcomingCount(String employeeId);

    long getCompletedCount(String employeeId);

    long getPendingFeedbackCount(String employeeId);

    // All assigned interviews
    List<Interview> getAllAssignedInterviews(String employeeId);

    // View interview (employee ownership validation)
    Interview getAssignedInterview(Long id, String employeeId);

    // Submit interview feedback
    void submitFeedback(
            Long id,
            String employeeId,
            String feedback,
            String result
    );
}
