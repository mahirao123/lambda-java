package com.springboot.scm.services.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.Interview;
import com.springboot.scm.enums.InterviewResult;
import com.springboot.scm.enums.InterviewStatus;
import com.springboot.scm.repositories.InterviewRepo;
import com.springboot.scm.services.InterviewService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class InterviewServiceImpl implements InterviewService {

	@Autowired
    private  InterviewRepo interviewRepo;

    @Override
    public Interview saveInterview(Interview interview) {

        if (interview.getStatus() == null) {
            interview.setStatus(InterviewStatus.SCHEDULED);
        }

        return interviewRepo.save(interview);
    }

    @Override
    public Interview updateInterview(Interview interview) {

        if (interview.getId() == null ||
            !interviewRepo.existsById(interview.getId())) {

            throw new RuntimeException("Interview not found");
        }

        return interviewRepo.save(interview);
    }

    @Override
    public void deleteInterview(Long id) {

        if (!interviewRepo.existsById(id)) {
            throw new RuntimeException("Interview not found");
        }

        interviewRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Interview> getAllInterviews() {
        return interviewRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Interview> getInterviewById(Long id) {
        return interviewRepo.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Interview> getInterviewsByStatus(InterviewStatus status) {
        return interviewRepo.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Interview> getInterviewsByDate(LocalDate date) {
        return interviewRepo.findByInterviewDate(date);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Interview> searchByCandidateEmail(String email) {
        return interviewRepo.findByCandidateEmailContainingIgnoreCase(email);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Interview> getInterviewsBetweenDates(
            LocalDate startDate,
            LocalDate endDate) {

        return interviewRepo
                .findByInterviewDateBetweenOrderByInterviewDateAscInterviewTimeAsc(
                        startDate, endDate);
    }
   

    @Override
    public List<Interview> getUpcomingInterviews(String employeeId) {

        return interviewRepo
                .findByInterviewerEmployeeIdAndInterviewDateGreaterThanEqualAndStatusInOrderByInterviewDateAscInterviewTimeAsc(
                        employeeId,
                        LocalDate.now(),
                        List.of(InterviewStatus.SCHEDULED,InterviewStatus.RESCHEDULED)
                );
    }

    @Override
    public List<Interview> getCompletedInterviews(String employeeId) {

        return interviewRepo
                .findByInterviewerEmployeeIdAndStatusOrderByInterviewDateDescInterviewTimeDesc(
                        employeeId,
                        InterviewStatus.COMPLETED
                );
    }

    @Override
    public List<Interview> getPendingFeedback(String employeeId) {

        return getCompletedInterviews(employeeId)
                .stream()
                .filter(interview ->
                        interview.getFeedback() == null
                        || interview.getFeedback().isBlank()
                )
                .toList();
    }

    @Override
    public List<Interview> getAllAssignedInterviews(String employeeId) {

        return interviewRepo
                .findByInterviewerEmployeeIdOrderByInterviewDateDescInterviewTimeDesc(
                        employeeId
                );
    }

    @Override
    public Interview getAssignedInterview(Long id, String employeeId) {

        return interviewRepo
                .findByIdAndInterviewerEmployeeId(id, employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Interview not found or you are not authorized."
                        )
                );
    }

    @Override
    @Transactional
    public void submitFeedback(
            Long id,
            String employeeId,
            String feedback,
            String result
    ) {

        Interview interview = getAssignedInterview(id, employeeId);

        // Feedback only after interview completion
        if (interview.getStatus() != InterviewStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Feedback can only be submitted after interview completion."
            );
        }

        // Prevent duplicate feedback submission
        if (interview.getFeedback() != null
                && !interview.getFeedback().isBlank()) {

            throw new IllegalStateException(
                    "Feedback has already been submitted."
            );
        }

        if (feedback == null || feedback.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter interview feedback."
            );
        }

        if (feedback.length() > 5000) {
            throw new IllegalArgumentException(
                    "Feedback cannot exceed 5000 characters."
            );
        }

        InterviewResult interviewResult;

        try {
            interviewResult = InterviewResult.valueOf(result);
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Invalid interview result."
            );
        }

        if (interviewResult == InterviewResult.PENDING) {
            throw new IllegalArgumentException(
                    "Please select a final interview result."
            );
        }

        interview.setFeedback(feedback.trim());
        interview.setResult(interviewResult);

        interviewRepo.save(interview);
    }

    @Override
    public long getTotalAssigned(String employeeId) {

        return interviewRepo.countByInterviewerEmployeeId(employeeId);
    }

    @Override
    public long getUpcomingCount(String employeeId) {

        return interviewRepo
                .findByInterviewerEmployeeIdAndInterviewDateGreaterThanEqualAndStatusInOrderByInterviewDateAscInterviewTimeAsc(
                        employeeId,
                        LocalDate.now(),
                        List.of(InterviewStatus.SCHEDULED,InterviewStatus.RESCHEDULED)
                ).size();
    }

    @Override
    public long getCompletedCount(String employeeId) {

        return interviewRepo.countByInterviewerEmployeeIdAndStatus(
                employeeId,
                InterviewStatus.COMPLETED
        );
    }

    @Override
    public long getPendingFeedbackCount(String employeeId) {

        return getPendingFeedback(employeeId).size();
    }
    
}