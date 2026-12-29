package com.springboot.scm.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.springboot.scm.entities.Interview;
import com.springboot.scm.enums.InterviewStatus;

public interface InterviewService {

    Interview saveInterview(Interview interview);

    Interview updateInterview(Interview interview);

    void deleteInterview(Long id);

    List<Interview> getAllInterviews();

    Optional<Interview> getInterviewById(Long id);

    List<Interview> getInterviewsByStatus(InterviewStatus status);

    List<Interview> getInterviewsByDate(LocalDate date);

    List<Interview> searchByCandidateEmail(String email);
    
    List<Interview> getInterviewsBetweenDates(
            LocalDate startDate,
            LocalDate endDate
    );
    
    List<Interview> getUpcomingInterviews(String employeeId);

    List<Interview> getCompletedInterviews(String employeeId);

    List<Interview> getPendingFeedback(String employeeId);

    List<Interview> getAllAssignedInterviews(String employeeId);

    Interview getAssignedInterview(Long id, String employeeId);

    void submitFeedback(
            Long id,
            String employeeId,
            String feedback,
            String result
    );

    long getTotalAssigned(String employeeId);

    long getUpcomingCount(String employeeId);
    
    long getCompletedCount(String employeeId);

    long getPendingFeedbackCount(String employeeId);
    
}