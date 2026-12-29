
package com.springboot.scm.employeeController;

import java.util.List;
import java.util.Collections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.entities.Interview;
import com.springboot.scm.entities.Opening;
import com.springboot.scm.enums.InterviewResult;
import com.springboot.scm.enums.InterviewStatus;

import com.springboot.scm.services.InterviewService;
import com.springboot.scm.services.OpeningService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/hr/interviews")
@RequiredArgsConstructor
public class InterviewController {

	@Autowired
    private  InterviewService interviewService;
	
	@Autowired
    private  OpeningService openingService;
	
	@Autowired
    private  EmployeeService employeeService;

    // ==========================================
    // INTERVIEW DASHBOARD
    // ==========================================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        List<Interview> interviews = interviewService.getAllInterviews();

        long totalInterviews = interviews.size();

        long scheduledInterviews = interviews.stream()
                .filter(i -> i.getStatus() == InterviewStatus.SCHEDULED)
                .count();

        long completedInterviews = interviews.stream()
                .filter(i -> i.getStatus() == InterviewStatus.COMPLETED)
                .count();

        long selectedCandidates = interviews.stream()
                .filter(i -> i.getResult() == InterviewResult.SELECTED)
                .count();

        long rejectedCandidates = interviews.stream()
                .filter(i -> i.getResult() == InterviewResult.REJECTED)
                .count();

        model.addAttribute("interviews", interviews);
        model.addAttribute("totalInterviews", totalInterviews);
        model.addAttribute("scheduledInterviews", scheduledInterviews);
        model.addAttribute("completedInterviews", completedInterviews);
        model.addAttribute("selectedCandidates", selectedCandidates);
        model.addAttribute("rejectedCandidates", rejectedCandidates);

        return "hr/interviews/dashboard";
    }

    // ==========================================
    // ALL INTERVIEWS
    // ==========================================

    @GetMapping("/list")
    public String interviewList(Model model) {

        model.addAttribute(
                "interviews",
                interviewService.getAllInterviews()
        );

        return "hr/interviews/list";
    }

    // ==========================================
    // SCHEDULE INTERVIEW PAGE
    // ==========================================

    @GetMapping("/schedule")
    public String scheduleInterview(Model model) {

        model.addAttribute("interview", new Interview());

        loadFormData(model);

        return "hr/interviews/schedule";
    }

    // ==========================================
    // SAVE NEW INTERVIEW
    // ==========================================

    @PostMapping("/save")
    public String saveInterview(
            @ModelAttribute("interview") Interview interview,
            @RequestParam("openingId") String openingId,
            @RequestParam(value = "interviewerId", required = false)
            String interviewerId,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            Opening opening = openingService.getById(openingId)
                    .orElseThrow(() ->
                            new RuntimeException("Job opening not found"));

            interview.setOpening(opening);

            if (interviewerId != null && !interviewerId.isBlank()) {

                EmployeeDetails interviewer =
                        employeeService.getByEmployeeId(interviewerId)
                                .orElseThrow(() ->
                                        new RuntimeException("Interviewer not found"));

                interview.setInterviewer(interviewer);
            } else {
                interview.setInterviewer(null);
            }

            interviewService.saveInterview(interview);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Interview scheduled successfully."
            );

            return "redirect:/hr/interviews/list";

        } catch (Exception e) {

            model.addAttribute("error", e.getMessage());

            loadFormData(model);

            return "hr/interviews/schedule";
        }
    }

    // ==========================================
    // VIEW INTERVIEW DETAILS
    // ==========================================

    @GetMapping("/view/{id}")
    public String viewInterview(
            @PathVariable Long id,
            Model model) {

        Interview interview = interviewService.getInterviewById(id)
                .orElseThrow(() ->
                        new RuntimeException("Interview not found"));

        model.addAttribute("interview", interview);

        return "hr/interviews/view";
    }

    // ==========================================
    // EDIT INTERVIEW PAGE
    // ==========================================

    @GetMapping("/edit/{id}")
    public String editInterview(
            @PathVariable Long id,
            Model model) {

        Interview interview = interviewService.getInterviewById(id)
                .orElseThrow(() ->
                        new RuntimeException("Interview not found"));

        model.addAttribute("interview", interview);

        model.addAttribute(
                "openingId",
                interview.getOpening().getId()
        );

        model.addAttribute(
                "interviewerId",
                interview.getInterviewer() != null
                        ? interview.getInterviewer().getEmployeeId()
                        : ""
        );

        loadFormData(model);

        return "hr/interviews/edit";
    }

    // ==========================================
    // UPDATE INTERVIEW
    // ==========================================

    @PostMapping("/update/{id}")
    public String updateInterview(
    		@Valid @ModelAttribute("interview") Interview interview,
    		BindingResult result,
            @PathVariable Long id,
            @ModelAttribute("interview") Interview formInterview,
            @RequestParam("openingId") String openingId,
            @RequestParam(value = "interviewerId", required = false)
            String interviewerId,
            Model model,
            RedirectAttributes redirectAttributes) {


        try {

            Interview existingInterview =
                    interviewService.getInterviewById(id)
                            .orElseThrow(() ->
                                    new RuntimeException("Interview not found"));

            Opening opening = openingService.getById(openingId)
                    .orElseThrow(() ->
                            new RuntimeException("Job opening not found"));

            // Update candidate details
            existingInterview.setCandidateName(
                    formInterview.getCandidateName());

            existingInterview.setCandidateEmail(
                    formInterview.getCandidateEmail());

            existingInterview.setCandidatePhone(
                    formInterview.getCandidatePhone());

            // Update interview details
            existingInterview.setOpening(opening);

            existingInterview.setInterviewRound(
                    formInterview.getInterviewRound());

            existingInterview.setInterviewDate(
                    formInterview.getInterviewDate());

            existingInterview.setInterviewTime(
                    formInterview.getInterviewTime());

            existingInterview.setInterviewMode(
                    formInterview.getInterviewMode());

            existingInterview.setMeetingLink(
                    formInterview.getMeetingLink());

            existingInterview.setInterviewLocation(
                    formInterview.getInterviewLocation());

            // Update interviewer
            if (interviewerId != null && !interviewerId.isBlank()) {

                EmployeeDetails interviewer =
                        employeeService.getByEmployeeId(interviewerId)
                                .orElseThrow(() ->
                                        new RuntimeException("Interviewer not found"));

                existingInterview.setInterviewer(interviewer);

            } else {
                existingInterview.setInterviewer(null);
            }

            // Update status and result
            existingInterview.setStatus(formInterview.getStatus());
            existingInterview.setResult(formInterview.getResult());
            existingInterview.setFeedback(formInterview.getFeedback());

            interviewService.updateInterview(existingInterview);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Interview updated successfully."
            );

            return "redirect:/hr/interviews/list";

        } catch (Exception e) {

            formInterview.setId(id);

            model.addAttribute("error", e.getMessage());

            model.addAttribute("openingId", openingId);
            model.addAttribute("interviewerId", interviewerId);

            loadFormData(model);

            return "hr/interviews/edit";
        }
    }

    // ==========================================
    // UPDATE INTERVIEW STATUS
    // ==========================================

    @PostMapping("/update-status/{id}")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam InterviewStatus status,
            RedirectAttributes redirectAttributes) {

        Interview interview = interviewService.getInterviewById(id)
                .orElseThrow(() ->
                        new RuntimeException("Interview not found"));

        interview.setStatus(status);

        interviewService.updateInterview(interview);

        redirectAttributes.addFlashAttribute(
                "success",
                "Interview status updated successfully."
        );

        return "redirect:/hr/interviews/list";
    }

    // ==========================================
    // UPDATE INTERVIEW RESULT AND FEEDBACK
    // ==========================================

    @PostMapping("/update-result/{id}")
    public String updateResult(
            @PathVariable Long id,
            @RequestParam InterviewResult result,
            @RequestParam(required = false) String feedback,
            RedirectAttributes redirectAttributes) {

        Interview interview = interviewService.getInterviewById(id)
                .orElseThrow(() ->
                        new RuntimeException("Interview not found"));

        interview.setResult(result);
        interview.setFeedback(feedback);

        interviewService.updateInterview(interview);

        redirectAttributes.addFlashAttribute(
                "success",
                "Interview result and feedback updated successfully."
        );

        return "redirect:/hr/interviews/list";
    }

    // ==========================================
    // DELETE INTERVIEW
    // ==========================================

    @PostMapping("/delete/{id}")
    public String deleteInterview(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        interviewService.deleteInterview(id);

        redirectAttributes.addFlashAttribute(
                "success",
                "Interview deleted successfully."
        );

        return "redirect:/hr/interviews/list";
    }

    // ==========================================
    // COMMON FORM DATA
    // ==========================================

    private void loadFormData(Model model) {

        model.addAttribute(
                "openingPage",
                openingService.getAllOpening()
        );

        model.addAttribute(
                "employees",
                employeeService.getAll()
        );

        model.addAttribute(
                "interviewModes",
                com.springboot.scm.enums.InterviewMode.values()
        );

        model.addAttribute(
                "interviewStatuses",
                InterviewStatus.values()
        );

        model.addAttribute(
                "interviewResults",
                InterviewResult.values()
        );
    }
    

 @GetMapping("/calendar")
public String interviewCalendar(
        @RequestParam(required = false) String month,
        Model model) {

    YearMonth selectedMonth;

    try {
        selectedMonth = (month == null || month.isBlank())
                ? YearMonth.now()
                : YearMonth.parse(month);
    } catch (Exception ex) {
        selectedMonth = YearMonth.now();
    }

    LocalDate firstDay = selectedMonth.atDay(1);
    LocalDate lastDay = selectedMonth.atEndOfMonth();

    // Calendar starts Monday and ends Sunday
    LocalDate calendarStart = firstDay.with(
            TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    LocalDate calendarEnd = lastDay.with(
            TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

    // Generate calendar days
    List<LocalDate> calendarDays = new ArrayList<>();

    for (LocalDate date = calendarStart;
            !date.isAfter(calendarEnd);
            date = date.plusDays(1)) {

        calendarDays.add(date);
    }

    // Fetch interviews
    List<Interview> interviews =
            interviewService.getInterviewsBetweenDates(
                    calendarStart, calendarEnd);

    // Group interviews using String keys (yyyy-MM-dd)


    Map<LocalDate, List<Interview>> interviewsByDate =
            interviews.stream()
                    .filter(i -> i.getInterviewDate() != null)
                    .collect(Collectors.groupingBy(
                            Interview::getInterviewDate
                    ));

    // Debug
    System.out.println("Total Calendar Interviews: " + interviews.size());

    System.out.println("Interview Map: " + interviewsByDate);

    for (LocalDate day : calendarDays) {

        String dayKey = day.toString();

        System.out.println(
                "Date: " + dayKey
                + " | Interviews: "
                + interviewsByDate.getOrDefault(dayKey, List.of()).size()
        );
    }

    model.addAttribute("calendarDays", calendarDays);
    model.addAttribute("interviewsByDate", interviewsByDate);
    model.addAttribute("selectedMonth", selectedMonth);

    model.addAttribute("monthLabel",
            selectedMonth.format(
                    DateTimeFormatter.ofPattern("MMMM yyyy")));

    model.addAttribute("previousMonth",
            selectedMonth.minusMonths(1).toString());

    model.addAttribute("nextMonth",
            selectedMonth.plusMonths(1).toString());

    model.addAttribute("today", LocalDate.now());

    return "hr/interviews/calendar";
}
    
}
