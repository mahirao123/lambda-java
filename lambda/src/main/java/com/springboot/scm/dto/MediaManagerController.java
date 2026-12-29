package com.springboot.scm.dto;


import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.entities.Podcast;
import com.springboot.scm.entities.ReporterAssignment;
import com.springboot.scm.services.PodcastService;
import com.springboot.scm.services.ReporterAssignmentService;

@Controller
@RequestMapping("/mediaManager")
@RequiredArgsConstructor
public class MediaManagerController {

	@Autowired
    private  PodcastService podcastService;
    
	@Autowired
    private  EmployeeService employeeService;
	
	@Autowired
	private  ReporterAssignmentService assignmentService;

    private EmployeeDetails getManager(Principal principal) {
        return employeeService.getEmployeeByEmail(principal.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Manager not found."));
    }
    
    private List<EmployeeDetails> getReporters() {
        return employeeService.getAll().stream()
                .filter(e -> e.getRole() != null
                && e.getRole().equalsIgnoreCase("ROLE_Reporter"))
        .toList();
    }

    
    // Manager dashboard
    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication, Model model) {

        EmployeeDetails manager =
        		getManager(authentication);



        String managerId = (String) manager.getEmployeeId();

        var assignments = assignmentService.getManagerAssignments(managerId);

        model.addAttribute("loggedInEmployee", manager);
        model.addAttribute("reporters", getReporters());
        model.addAttribute("assignments", assignments);

        model.addAttribute("totalReporters", getReporters().size());
        model.addAttribute("totalAssignments", assignments.size());

        model.addAttribute("assignedCount",
                assignments.stream()
                    .filter(a -> "ASSIGNED".equals(a.getStatus()))
                    .count());

        model.addAttribute("inProgressCount",
                assignments.stream()
                    .filter(a -> "IN_PROGRESS".equals(a.getStatus()))
                    .count());

        model.addAttribute("submittedCount",
                assignments.stream()
                    .filter(a -> "SUBMITTED".equals(a.getStatus()))
                    .count());

        model.addAttribute("approvedCount",
                assignments.stream()
                    .filter(a -> "APPROVED".equals(a.getStatus()))
                    .count());

        model.addAttribute("rejectedCount",
                assignments.stream()
                    .filter(a -> "REJECTED".equals(a.getStatus()))
                    .count());

        return "mediaManager/dashboard";
    }

    @GetMapping("/reporters")
    public String reporters(
            Authentication authentication, Model model) {

        EmployeeDetails manager =
        		getManager(authentication);


        model.addAttribute("loggedInEmployee", manager);
        model.addAttribute("reporters", getReporters());

        return "mediaManager/reporters/list";
    }
 


    @GetMapping("assignment/add")
    public String add(
            Authentication auth, Model model) {

        model.addAttribute("loggedInEmployee", getManager(auth));
        model.addAttribute("reporters", getReporters());
        model.addAttribute("assignment", new ReporterAssignment());

        return "mediaManager/assignments/add";
    }

    @PostMapping("assignment/save")
    public String save(
            @ModelAttribute ReporterAssignment assignment,
            @RequestParam String reporterId,
            Authentication auth,
            RedirectAttributes redirect) {

        try {
            EmployeeDetails manager = getManager(auth);

            EmployeeDetails reporter =
                    employeeService.getByEmployeeId(reporterId)
                    .orElseThrow(() ->
                        new RuntimeException("Reporter not found"));

            if (!"ROLE_Reporter".equalsIgnoreCase(reporter.getRole())) {
                throw new IllegalArgumentException(
                        "Selected employee is not a reporter.");
            }

            assignment.setReporter(reporter);

            // Always set the currently logged-in manager.
            assignment.setAssignedBy(manager);

            assignmentService.createAssignment(assignment);

            redirect.addFlashAttribute(
                    "successMessage",
                    "Reporter assignment created successfully.");

        } catch (Exception e) {
            redirect.addFlashAttribute(
                    "errorMessage", e.getMessage());

            return "redirect:/mediaManager/assignment/add";
        }

        return "redirect:/mediaManager/assignments";
    }

    @GetMapping("/assignments")
    public String list(
            Authentication auth, Model model) {

        EmployeeDetails manager = getManager(auth);

        model.addAttribute("loggedInEmployee", manager);

        model.addAttribute("assignments",
                assignmentService.getManagerAssignments(
                        manager.getEmployeeId()));

        return "mediaManager/assignments/list";
    }

    @GetMapping("/assignment/{id}")
    public String view(
            @PathVariable Long id,
            Authentication auth,
            Model model,
            RedirectAttributes redirect) {

        EmployeeDetails manager = getManager(auth);

        ReporterAssignment assignment =
                assignmentService.getAssignment(id);

        if (!assignment.getAssignedBy().getEmployeeId()
                .equals(manager.getEmployeeId())) {

            redirect.addFlashAttribute(
                    "errorMessage", "You cannot access this assignment.");

            return "redirect:/mediaManager/assignments";
        }

        model.addAttribute("loggedInEmployee", manager);
        model.addAttribute("assignment", assignment);

        return "mediaManager/assignments/view";
    }

    @GetMapping("/assignment/edit/{id}")
    public String edit(
            @PathVariable Long id,
            Authentication auth,
            Model model,
            RedirectAttributes redirect) {

        EmployeeDetails manager = getManager(auth);

        ReporterAssignment assignment =
                assignmentService.getAssignment(id);

        if (!assignment.getAssignedBy().getEmployeeId()
                .equals(manager.getEmployeeId())
                || !List.of("ASSIGNED", "REJECTED")
                    .contains(assignment.getStatus())) {

            redirect.addFlashAttribute(
                    "errorMessage",
                    "This assignment cannot be edited.");

            return "redirect:/mediaManager/assignments";
        }
        
        System.out.println("Assignment ID: " + assignment.getId());

        System.out.println("Deadline from DB: " + assignment.getDeadline());
        

        model.addAttribute("loggedInEmployee", manager);
        model.addAttribute("reporters", getReporters());
        model.addAttribute("assignment", assignment);

        return "mediaManager/assignments/edit";
    }

    @PostMapping("/assignment/update/{id}")
    public String update(
            @PathVariable Long id,
            @ModelAttribute ReporterAssignment updated,
            @RequestParam String reporterId,
            Authentication auth,
            RedirectAttributes redirect) {

        EmployeeDetails manager = getManager(auth);
        ReporterAssignment existing =
                assignmentService.getAssignment(id);

        if (!existing.getAssignedBy().getEmployeeId()
                .equals(manager.getEmployeeId())) {

            redirect.addFlashAttribute(
                    "errorMessage", "Unauthorized operation.");

            return "redirect:/mediaManager/assignments";
        }

        EmployeeDetails reporter =
                employeeService.getByEmployeeId(reporterId).get();

        if (!"ROLE_Reporter".equalsIgnoreCase(reporter.getRole())) {
            redirect.addFlashAttribute(
                    "errorMessage", "Invalid reporter selected.");

            return "redirect:/mediaManager/assignments";
        }

        updated.setReporter(reporter);

        assignmentService.updateAssignment(id, updated);

        // Save the reporter change separately.
        existing.setReporter(reporter);

        redirect.addFlashAttribute(
                "successMessage",
                "Assignment updated successfully.");

        return "redirect:/mediaManager/assignments";
    }

    @PostMapping("assignment/review/{id}")
    public String review(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String remarks,
            Authentication auth,
            RedirectAttributes redirect) {

        EmployeeDetails manager = getManager(auth);

        ReporterAssignment assignment =
                assignmentService.getAssignment(id);

        if (!assignment.getAssignedBy().getEmployeeId()
                .equals(manager.getEmployeeId())) {

            redirect.addFlashAttribute(
                    "errorMessage", "Unauthorized operation.");

            return "redirect:/mediaManager/assignments";
        }

        assignmentService.reviewAssignment(id, status, remarks);

        redirect.addFlashAttribute(
                "successMessage",
                "Assignment reviewed successfully.");

        return "redirect:/media-manager/assignments/" + id;
    }

    @PostMapping("/assignment/delete/{id}")
    public String delete(
            @PathVariable Long id,
            Authentication auth,
            RedirectAttributes redirect) {

        EmployeeDetails manager = getManager(auth);

        ReporterAssignment assignment =
                assignmentService.getAssignment(id);

        if (!assignment.getAssignedBy().getEmployeeId()
                .equals(manager.getEmployeeId())) {

            redirect.addFlashAttribute(
                    "errorMessage", "Unauthorized operation.");

            return "redirect:/mediaManager/assignments";
        }

        if (!List.of("ASSIGNED", "REJECTED")
                .contains(assignment.getStatus())) {

            redirect.addFlashAttribute(
                    "errorMessage",
                    "Only assigned or rejected assignments can be deleted.");

            return "redirect:/mediaManager/assignments";
        }

        assignmentService.deleteAssignment(id);

        redirect.addFlashAttribute(
                "successMessage", "Assignment deleted successfully.");

        return "redirect:/mediaManager/assignments";
    }
    
    
    @GetMapping("/podcasts")
    public String dashboard(Principal principal, Model model) {

        EmployeeDetails manager = getManager(principal);
        String managerId = manager.getEmployeeId();

        model.addAttribute("loggedInEmployee", manager);

        model.addAttribute(
                "podcasts",
                podcastService.getManagerPodcasts(managerId));

        model.addAttribute(
                "totalPodcasts",
                podcastService.countManagerPodcasts(managerId));

        model.addAttribute(
                "pendingReview",
                podcastService.countManagerPendingReview(managerId));

        model.addAttribute(
                "publishedPodcasts",
                podcastService.countManagerPublished(managerId));

        return "mediaManager/podcasts/dashboard";
    }

    // Open assignment form
    @GetMapping("/podcasts/assign")
    public String assignForm(
            Principal principal,
            Model model) {

        model.addAttribute("loggedInEmployee", getManager(principal));
        model.addAttribute("podcast", new Podcast());

        return "mediaManager/podcasts/assign";
    }

    // Assign podcast to any selected employee by email
    @PostMapping("/podcasts/assign")
    public String assignPodcast(
            @RequestParam String employeeEmail,
            @ModelAttribute Podcast podcast,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        EmployeeDetails manager = getManager(principal);

        EmployeeDetails employee = employeeService.getEmployeeByEmail(
        		employeeEmail.trim().toLowerCase()
        )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Assigned employee not found."));

        podcastService.assignPodcast(manager, employee, podcast);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Podcast assigned to " + employee.getName()
                        + " successfully.");

        return "redirect:/mediaManager/podcasts";
    }

    // View assigned podcast
    @GetMapping("/podcasts/{id}")
    public String viewPodcast(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        EmployeeDetails manager = getManager(principal);

        Podcast podcast = podcastService.getManagerPodcast(
                id, manager.getEmployeeId());

        model.addAttribute("loggedInEmployee", manager);
        model.addAttribute("podcast", podcast);

        return "mediaManager/podcasts/view";
    }

    // Approve
    @PostMapping("/podcasts/approve/{id}")
    public String approve(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        podcastService.approvePodcast(id, getManager(principal));

        redirectAttributes.addFlashAttribute(
                "successMessage", "Podcast approved successfully.");

        return "redirect:/mediaManager/podcasts";
    }

    // Reject
    @PostMapping("/podcasts/reject/{id}")
    public String reject(
            @PathVariable Long id,
            @RequestParam String remarks,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        podcastService.rejectPodcast(
                id, getManager(principal), remarks);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Podcast returned to the employee.");

        return "redirect:/mediaManager/podcasts";
    }

    // Publish approved podcast
    @PostMapping("/podcasts/publish/{id}")
    public String publish(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        podcastService.publishPodcast(id, getManager(principal));

        redirectAttributes.addFlashAttribute(
                "successMessage", "Podcast published successfully.");

        return "redirect:/mediaManager/podcasts";
    }
}

