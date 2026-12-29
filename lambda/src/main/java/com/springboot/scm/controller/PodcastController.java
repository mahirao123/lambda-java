package com.springboot.scm.controller;


import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.entities.Podcast;
import com.springboot.scm.repositories.PodcastRepo;
import com.springboot.scm.services.PodcastService;

@Controller
@RequestMapping("/podcasts")
@RequiredArgsConstructor
public class PodcastController {

	@Autowired
    private PodcastService podcastService;
	
	@Autowired
	private PodcastRepo podcastRepo;
	
	@Autowired
    private  EmployeeService employeeService;

    private EmployeeDetails getLoggedInAnchor(Principal principal) {

        if (principal == null) {
            throw new IllegalStateException("User is not authenticated.");
        }

        return employeeService.getEmployeeByEmail(principal.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found."));
    }

    // Podcast dashboard/list
    @GetMapping("/dashboard")
    public String podcasts(Principal principal, Model model) {

        EmployeeDetails anchor = getLoggedInAnchor(principal);
        String employeeId = anchor.getEmployeeId();

        model.addAttribute("loggedInEmployee", anchor);
        model.addAttribute(
                "podcasts", podcastService.getMyPodcasts(employeeId));

        model.addAttribute(
                "totalPodcasts", podcastService.countMyPodcasts(employeeId));

//        model.addAttribute(
//                "draftPodcasts", podcastService.);

        model.addAttribute(
                "pendingPodcasts", podcastService.countMyPendingPodcasts(employeeId));

        model.addAttribute(
                "publishedPodcasts", podcastService.countMyPublishedPodcasts(employeeId));

        return "productionTeam/podcasts/dashboard";
    }

    // Open create form
    @GetMapping("/add")
    public String addPodcast(Principal principal, Model model) {

        model.addAttribute("loggedInEmployee", getLoggedInAnchor(principal));
        model.addAttribute("podcast", new Podcast());

        return "productionTeam/podcasts/podcast-form";
    }

    // Save new podcast
    @PostMapping("/save")
    public String savePodcast(
            @ModelAttribute("podcast") Podcast podcast,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        EmployeeDetails anchor = getLoggedInAnchor(principal);

        podcastService.savePodcast(podcast);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Podcast saved successfully as draft.");

        return "redirect:/podcasts/dashboard";
    }

    // View podcast details
    @GetMapping("/{id}")
    public String viewPodcast(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        EmployeeDetails anchor = getLoggedInAnchor(principal);

        Podcast podcast = podcastService.getMyPodcast(
                id, anchor.getEmployeeId());

        model.addAttribute("loggedInEmployee", anchor);
        model.addAttribute("podcast", podcast);

        return "productionTeam/anchor/podcast-view";
    }

    // Open edit form
    @GetMapping("/edit/{id}")
    public String editPodcast(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        EmployeeDetails employee = getLoggedInAnchor(principal);

        Podcast podcast = podcastService.getMyPodcast(
                id, employee.getEmployeeId());

        model.addAttribute("loggedInEmployee", employee);
        model.addAttribute("podcast", podcast);

        return "productionTeam/podcasts/podcast-form";
    }

    // Update podcast
    @PostMapping("/update/{id}")
    public String updatePodcast(
            @PathVariable Long id,
            @ModelAttribute("podcast") Podcast podcast,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        EmployeeDetails employee = getLoggedInAnchor(principal);

        podcastService.updateMyPodcast(id, employee.getEmployeeId(), podcast);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Podcast updated successfully.");

        return "redirect:/podcasts/dashboard";
    }

    // Submit podcast for Editor review
    @PostMapping("/submit/{id}")
    public String submitPodcast(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        EmployeeDetails anchor = getLoggedInAnchor(principal);

        podcastService.submitPodcast(id, anchor.getEmployeeId());

        redirectAttributes.addFlashAttribute(
                "successMessage", "Podcast submitted for review successfully.");

        return "redirect:/podcasts/dashboard";
    }
}
