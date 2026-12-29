package com.springboot.scm.employeeController;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import lombok.RequiredArgsConstructor;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.services.AnchorService;
import com.springboot.scm.services.PodcastService;

@Controller
@RequestMapping("/anchor")
@RequiredArgsConstructor
public class AnchorController {
	
	@Autowired
	private  PodcastService podcastService;
	
	@Autowired
    private  EmployeeService employeeService;
    
	@Autowired
    private  AnchorService anchorService;

    private EmployeeDetails currentEmployee(Authentication authentication) {
        return employeeService.getEmployeeByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Logged-in employee not found."));
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        EmployeeDetails employee = currentEmployee(auth);
        String id = employee.getEmployeeId();
        
        String employeeId = employee.getEmployeeId();

        model.addAttribute(
                "totalPodcasts",
                podcastService.countMyPodcasts(employeeId));

        model.addAttribute(
                "pendingPodcasts",
                podcastService.countMyPendingPodcasts(employeeId));

        model.addAttribute(
                "publishedPodcasts",
                podcastService.countMyPublishedPodcasts(employeeId));
        model.addAttribute("loggedInEmployee", employee);
        model.addAttribute("assignedScripts", anchorService.countAssignments(id));
        model.addAttribute("pendingAssignments", anchorService.countPendingAssignments(id));
        model.addAttribute("todayShows", anchorService.countTodayShows(id));
        model.addAttribute("completedRecordings",
                anchorService.getRecordings(id).stream().filter(r -> "APPROVED".equalsIgnoreCase(r.getStatus())).count());
        model.addAttribute("pendingRecordings", anchorService.countPendingRecordings(id));
        model.addAttribute("totalVideos", anchorService.countRecordings(id));
        model.addAttribute("recentAssignments", anchorService.getAssignments(id).stream().limit(5).toList());
        model.addAttribute("upcomingShows", anchorService.getUpcomingShows(id).stream().limit(5).toList());
        model.addAttribute("recentVideos", anchorService.getRecordings(id).stream().limit(5).toList());
        return "productionTeam/anchor/dashboard";
    }

    
    
    @GetMapping("/scripts")
    public String scripts(Authentication auth, Model model) {
        EmployeeDetails e = currentEmployee(auth);
        model.addAttribute("loggedInEmployee", e);
        model.addAttribute("assignments", anchorService.getAssignments(e.getEmployeeId()));
        return "productionTeam/anchor/scripts";
    }

    @GetMapping("/scripts/{id}")
    public String scriptView(@PathVariable Long id, Authentication auth, Model model) {
        EmployeeDetails e = currentEmployee(auth);
        model.addAttribute("loggedInEmployee", e);
        model.addAttribute("assignment", anchorService.getAssignment(id, e.getEmployeeId()));
        return "productionTeam/anchor/script-view";
    }

    @GetMapping("/teleprompter/{id}")
    public String teleprompter(@PathVariable Long id, Authentication auth, Model model) {
        EmployeeDetails e = currentEmployee(auth);
        model.addAttribute("loggedInEmployee", e);
        model.addAttribute("assignment", anchorService.getAssignment(id, e.getEmployeeId()));
        return "productionTeam/anchor/teleprompter";
    }

    @PostMapping("/scripts/{id}/status")
    public String updateScriptStatus(@PathVariable Long id, @RequestParam String status,
                                     Authentication auth, RedirectAttributes ra) {
        EmployeeDetails e = currentEmployee(auth);
        anchorService.updateAssignmentStatus(id, e.getEmployeeId(), status);
        ra.addFlashAttribute("successMessage", "Script status updated.");
        return "redirect:/anchor/scripts/" + id;
    }

    @GetMapping("/schedule")
    public String schedule(Authentication auth, Model model) {
        EmployeeDetails e = currentEmployee(auth);
        model.addAttribute("loggedInEmployee", e);
        model.addAttribute("shows", anchorService.getAllShows(e.getEmployeeId()));
        return "productionTeam/anchor/schedule";
    }

    @GetMapping("/recordings")
    public String recordings(Authentication auth, Model model) {
        EmployeeDetails e = currentEmployee(auth);
        model.addAttribute("loggedInEmployee", e);
        model.addAttribute("recordings", anchorService.getRecordings(e.getEmployeeId()));
        model.addAttribute("assignments", anchorService.getAssignments(e.getEmployeeId()));
        return "productionTeam/anchor/recordings";
    }

    @PostMapping("/recordings")
    public String submitRecording(@RequestParam String title,
                                  @RequestParam(required = false) String videoUrl,
                                  @RequestParam(required = false) String remarks,
                                  @RequestParam(required = false) Long assignmentId,
                                  Authentication auth, RedirectAttributes ra) {
        EmployeeDetails e = currentEmployee(auth);
        anchorService.submitRecording(e, assignmentId, title, videoUrl, remarks);
        ra.addFlashAttribute("successMessage", "Recording submitted successfully for Editor review.");
        return "redirect:/anchor/recordings";
    }

    @GetMapping("/live")
    public String live(Authentication auth, Model model) {
        EmployeeDetails e = currentEmployee(auth);
        model.addAttribute("loggedInEmployee", e);
        model.addAttribute("shows", anchorService.getUpcomingShows(e.getEmployeeId()));
        return "productionTeam/anchor/live";
    }

    @GetMapping("/videos")
    public String videos(Authentication auth, Model model) {
        EmployeeDetails e = currentEmployee(auth);
        model.addAttribute("loggedInEmployee", e);
        model.addAttribute("recordings", anchorService.getRecordings(e.getEmployeeId()));
        
        return "productionTeam/anchor/videos";
    }

    @GetMapping("/performance")
    public String performance(Authentication auth, Model model) {
        EmployeeDetails e = currentEmployee(auth);
        String id = e.getEmployeeId();
        List<?> assignments = anchorService.getAssignments(id);
        List<?> recordings = anchorService.getRecordings(id);
        model.addAttribute("loggedInEmployee", e);
        model.addAttribute("totalAssignments", assignments.size());
        model.addAttribute("totalRecordings", recordings.size());
//        model.addAttribute("approvedRecordings", recordings.stream()
//                .map(x -> (com.springboot.scm.entity.AnchorRecording)x)
//                .filter(x -> "APPROVED".equalsIgnoreCase(x.getStatus())).count());
//        model.addAttribute("completedAssignments", assignments.stream()
//                .map(x -> (com.springboot.scm.entity.AnchorAssignment)x)
//                .filter(x -> "COMPLETED".equalsIgnoreCase(x.getStatus())).count());
        return "productionTeam/anchor/performance";
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        model.addAttribute("loggedInEmployee", currentEmployee(auth));
        return "productionTeam/anchor/profile";
    }
}
