
package com.springboot.scm.services.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.Interview;
import com.springboot.scm.enums.InterviewResult;
import com.springboot.scm.enums.InterviewStatus;
import com.springboot.scm.repositories.InterviewRepo;
import com.springboot.scm.services.InterviewerDashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class InterviewerDashboardServiceImpl
        implements InterviewerDashboardService {

    private final InterviewRepo interviewRepo;

    // 1. Upcoming interviews
    @Override
    @Transactional(readOnly = true)
    public List<Interview> getUpcomingInterviews(String employeeId) {

        return interviewRepo
                .findByInterviewerEmployeeIdAndInterviewDateGreaterThanEqualAndStatusInOrderByInterviewDateAscInterviewTimeAsc(
                        employeeId,
                        LocalDate.now(),
                        List.of(
                                InterviewStatus.SCHEDULED,
                                InterviewStatus.RESCHEDULED
                        )
                );
    }

    // 2. Completed interviews
    @Override
    @Transactional(readOnly = true)
    public List<Interview> getCompletedInterviews(String employeeId) {

        return interviewRepo
                .findByInterviewerEmployeeIdAndStatusOrderByInterviewDateDescInterviewTimeDesc(
                        employeeId,
                        InterviewStatus.COMPLETED
                );
    }

    // 3. Pending feedback
    @Override
    @Transactional(readOnly = true)
    public List<Interview> getPendingFeedback(String employeeId) {

        return interviewRepo.findPendingFeedback(
                employeeId,
                InterviewStatus.COMPLETED
        );
    }

    // 4. Total assigned interviews
    @Override
    @Transactional(readOnly = true)
    public long getTotalAssigned(String employeeId) {

        return interviewRepo.countByInterviewerEmployeeId(employeeId);
    }

    // 5. Upcoming interviews count
    @Override
    @Transactional(readOnly = true)
    public long getUpcomingCount(String employeeId) {

        return interviewRepo
                .countByInterviewerEmployeeIdAndInterviewDateGreaterThanEqualAndStatusIn(
                        employeeId,
                        LocalDate.now(),
                        List.of(
                                InterviewStatus.SCHEDULED,
                                InterviewStatus.RESCHEDULED
                        )
                );
    }

    // 6. Completed interviews count
    @Override
    @Transactional(readOnly = true)
    public long getCompletedCount(String employeeId) {

        return interviewRepo.countByInterviewerEmployeeIdAndStatus(
                employeeId,
                InterviewStatus.COMPLETED
        );
    }

    // 7. Pending feedback count
    @Override
    @Transactional(readOnly = true)
    public long getPendingFeedbackCount(String employeeId) {

        return interviewRepo.findPendingFeedback(
                employeeId,
                InterviewStatus.COMPLETED
        ).size();
    }

    // 8. All assigned interviews
    @Override
    @Transactional(readOnly = true)
    public List<Interview> getAllAssignedInterviews(String employeeId) {

        return interviewRepo.findByInterviewerEmployeeId(employeeId);
    }

    // 9. Get interview only if assigned to logged-in interviewer
    @Override
    @Transactional(readOnly = true)
    public Interview getAssignedInterview(Long id, String employeeId) {

        return interviewRepo
                .findByIdAndInterviewerEmployeeId(id, employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Interview not found or you are not authorized to access it."
                        )
                );
    }

    // 10. Submit feedback
    @Override
    public void submitFeedback(
            Long id,
            String employeeId,
            String feedback,
            String result
    ) {

        Interview interview = getAssignedInterview(id, employeeId);

        // Feedback is allowed only after completion
        if (interview.getStatus() != InterviewStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Feedback is allowed only after interview completion."
            );
        }

        // Validate feedback
        if (feedback == null || feedback.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter interview feedback."
            );
        }

        // Prevent duplicate feedback
        if (interview.getFeedback() != null
                && !interview.getFeedback().isBlank()) {

            throw new IllegalStateException(
                    "Feedback has already been submitted."
            );
        }

        // Validate result
        if (result == null || result.isBlank()) {
            throw new IllegalArgumentException(
                    "Please select an interview result."
            );
        }

        InterviewResult interviewResult;

        try {
            interviewResult = InterviewResult.valueOf(
                    result.trim().toUpperCase()
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid interview result selected."
            );
        }

        interview.setFeedback(feedback.trim());
        interview.setResult(interviewResult);

        interviewRepo.save(interview);
    }
}
