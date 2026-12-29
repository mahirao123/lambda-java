
package com.springboot.scm.employeeController;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import java.util.Locale;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.entities.Interview;
import com.springboot.scm.enums.InterviewResult;
import com.springboot.scm.enums.InterviewStatus;
import com.springboot.scm.services.InterviewerDashboardService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/interviewer")
@RequiredArgsConstructor
public class InterviewerController {

    private final InterviewerDashboardService dashboardService;
    private final EmployeeService employeeService;

    // =====================================================
    // GET LOGGED-IN EMPLOYEE
    // =====================================================

    private EmployeeDetails getLoggedInEmployee(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new RuntimeException("Employee is not authenticated");
        }

        return employeeService.getEmployeeByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));
    }

    // =====================================================
    // INTERVIEWER DASHBOARD
    // URL: /interviewer/dashboard
    // =====================================================

    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication,
            Model model) {

        EmployeeDetails employee = getLoggedInEmployee(authentication);

        String employeeId = employee.getEmployeeId();

        model.addAttribute("employee", employee);

        // Statistics
        model.addAttribute("totalAssigned",
                dashboardService.getTotalAssigned(employeeId));

        model.addAttribute("upcomingCount",
                dashboardService.getUpcomingCount(employeeId));

        model.addAttribute("completedCount",
                dashboardService.getCompletedCount(employeeId));

        model.addAttribute("pendingFeedbackCount",
                dashboardService.getPendingFeedbackCount(employeeId));

        // Interview lists
        model.addAttribute("interviews",
                dashboardService.getAllAssignedInterviews(employeeId));

        model.addAttribute("upcomingInterviews",
                dashboardService.getUpcomingInterviews(employeeId));

        model.addAttribute("completedInterviews",
                dashboardService.getCompletedInterviews(employeeId));

        model.addAttribute("pendingFeedback",
                dashboardService.getPendingFeedback(employeeId));

        return "interviewer/dashboard";
    }

 
// =====================================================
// ALL ASSIGNED INTERVIEWS
// URL: /interviewer/interviews
// =====================================================

@GetMapping("/interviews")
public String interviewList(

        Authentication authentication,

        @RequestParam(required = false)
        String status,

        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate date,

        @RequestParam(required = false)
        String search,

        @RequestParam(defaultValue = "1")
        int page,

        @RequestParam(defaultValue = "10")
        int size,

        Model model) {

    EmployeeDetails employee = getLoggedInEmployee(authentication);

    String employeeId = employee.getEmployeeId();

    // Get all interviews assigned to logged-in interviewer
    List<Interview> interviews =
            dashboardService.getAllAssignedInterviews(employeeId);

    // Validate page size
    if (!List.of(5, 10, 20, 50).contains(size)) {
        size = 10;
    }

    // Normalize search keyword
    String keyword = search == null
            ? ""
            : search.trim().toLowerCase(Locale.ROOT);

    // Filter interviews
    List<Interview> filteredInterviews = interviews.stream()

            // Status filter
            .filter(i -> status == null || status.isBlank()
                    || (i.getStatus() != null
                    && i.getStatus().name().equalsIgnoreCase(status)))

            // Date filter
            .filter(i -> date == null
                    || (i.getInterviewDate() != null
                    && i.getInterviewDate().equals(date)))

            // Candidate search
            .filter(i -> keyword.isBlank()
                    || (i.getCandidateName() != null
                    && i.getCandidateName().toLowerCase(Locale.ROOT)
                    .contains(keyword))
                    || (i.getCandidateEmail() != null
                    && i.getCandidateEmail().toLowerCase(Locale.ROOT)
                    .contains(keyword))
                    || (i.getCandidatePhone() != null
                    && i.getCandidatePhone().contains(keyword)))

  .sorted(
    Comparator.comparing(
        Interview::getInterviewDate,
        Comparator.nullsLast(Comparator.naturalOrder())
    ).thenComparing(
        Interview::getInterviewTime,
        Comparator.nullsLast(Comparator.naturalOrder())
    )
)
            .toList();

    // Pagination
    int totalItems = filteredInterviews.size();

    int totalPages = (int) Math.ceil(
            (double) totalItems / size
    );

    if (totalPages == 0) {
        page = 1;
    } else {
        page = Math.max(1, Math.min(page, totalPages));
    }

    int startIndex = (page - 1) * size;
    int endIndex = Math.min(startIndex + size, totalItems);

    List<Interview> paginatedInterviews =
            filteredInterviews.subList(startIndex, endIndex);

    // Model attributes
    model.addAttribute("startRecord",
            totalItems == 0 ? 0 : startIndex + 1);

    model.addAttribute("endRecord", endIndex);
    
    model.addAttribute("employee", employee);

    model.addAttribute("interviews", paginatedInterviews);

    model.addAttribute("selectedStatus", status);
    model.addAttribute("selectedDate", date);
    model.addAttribute("search", search);

    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("totalItems", totalItems);
    model.addAttribute("pageSize", size);

    model.addAttribute("pageSizes", List.of(5, 10, 20, 50));

    return "interviewer/interview-list";
}

    // =====================================================
    // VIEW INTERVIEW DETAILS
    // URL: /interviewer/interviews/{id}
    // =====================================================

    @GetMapping("/interviews/{id}")
    public String viewInterview(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        EmployeeDetails employee = getLoggedInEmployee(authentication);

        Interview interview = dashboardService.getAssignedInterview(
                id,
                employee.getEmployeeId()
        );

        model.addAttribute("employee", employee);
        model.addAttribute("interview", interview);

        return "interviewer/interview-view";
    }

    // =====================================================
    // FEEDBACK FORM
    // URL: /interviewer/interviews/feedback/{id}
    // =====================================================

    @GetMapping("/interviews/feedback/{id}")
    public String feedbackForm(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        EmployeeDetails employee = getLoggedInEmployee(authentication);

        Interview interview = dashboardService.getAssignedInterview(
                id,
                employee.getEmployeeId()
        );

        if (interview.getStatus() != InterviewStatus.COMPLETED) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Feedback is allowed only after interview completion."
            );

            return "redirect:/interviewer/interviews/" + id;
        }

        if (interview.getFeedback() != null
                && !interview.getFeedback().isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Feedback has already been submitted."
            );

            return "redirect:/interviewer/interviews/" + id;
        }

        model.addAttribute("employee", employee);
        model.addAttribute("interview", interview);
        model.addAttribute("results", InterviewResult.values());

        return "interviewer/feedback";
    }

    // =====================================================
    // SUBMIT FEEDBACK
    // URL: POST /interviewer/interviews/feedback/{id}
    // =====================================================

    @PostMapping("/interviews/feedback/{id}")
    public String submitFeedback(
            @PathVariable Long id,
            Authentication authentication,

            @RequestParam String feedback,
            @RequestParam String result,

            RedirectAttributes redirectAttributes) {

        try {

            EmployeeDetails employee = getLoggedInEmployee(authentication);

            dashboardService.submitFeedback(
                    id,
                    employee.getEmployeeId(),
                    feedback,
                    result
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Interview feedback submitted successfully."
            );

            return "redirect:/interviewer/interviews/" + id;

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            return "redirect:/interviewer/interviews/feedback/" + id;
        }
    }
}
