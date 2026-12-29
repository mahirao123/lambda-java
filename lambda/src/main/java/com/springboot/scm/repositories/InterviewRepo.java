
package com.springboot.scm.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.springboot.scm.entities.Interview;
import com.springboot.scm.enums.InterviewStatus;

public interface InterviewRepo extends JpaRepository<Interview, Long> {

    // Find interviews by status
    List<Interview> findByStatus(InterviewStatus status);

    // Find interviews by date
    List<Interview> findByInterviewDate(LocalDate interviewDate);

    // Search by candidate email
    List<Interview> findByCandidateEmailContainingIgnoreCase(String email);

    // Find interviews by opening ID
    List<Interview> findByOpeningId(String openingId);

    // Find interviews between dates
    @EntityGraph(attributePaths = {"opening", "interviewer"})
    List<Interview> findByInterviewDateBetweenOrderByInterviewDateAscInterviewTimeAsc(
            LocalDate startDate,
            LocalDate endDate
    );

    // All interviews assigned to an employee
    List<Interview> findByInterviewerEmployeeId(String employeeId);

    // Upcoming interviews
    List<Interview> findByInterviewerEmployeeIdAndInterviewDateGreaterThanEqualAndStatusInOrderByInterviewDateAscInterviewTimeAsc(
            String employeeId,
            LocalDate date,
            List<InterviewStatus> statuses
    );

    // Completed interviews
    List<Interview> findByInterviewerEmployeeIdAndStatusOrderByInterviewDateDescInterviewTimeDesc(
            String employeeId,
            InterviewStatus status
    );

    // Completed interviews where feedback is missing
    @Query("""
        SELECT i FROM Interview i
        WHERE i.interviewer.employeeId = :employeeId
        AND i.status = :status
        AND (i.feedback IS NULL OR TRIM(i.feedback) = '')
        ORDER BY i.interviewDate DESC, i.interviewTime DESC
    """)
    List<Interview> findPendingFeedback(
            @Param("employeeId") String employeeId,
            @Param("status") InterviewStatus status
    );

    // Total assigned interviews
    long countByInterviewerEmployeeId(String employeeId);

    // Count upcoming interviews
    long countByInterviewerEmployeeIdAndInterviewDateGreaterThanEqualAndStatusIn(
            String employeeId,
            LocalDate date,
            List<InterviewStatus> statuses
    );

    // Count completed interviews
    long countByInterviewerEmployeeIdAndStatus(
            String employeeId,
            InterviewStatus status
    );
    
    // All interviews assigned to an employee
    List<Interview> findByInterviewerEmployeeIdOrderByInterviewDateDescInterviewTimeDesc(
            String employeeId
    );

    // Find one interview assigned to an employee
    Optional<Interview> findByIdAndInterviewerEmployeeId(
            Long id,
            String employeeId
    );


    

}
