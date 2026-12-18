
package com.springboot.scm.employeeController;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.entities.SocialMediaUrls;
import com.springboot.scm.repositories.SocialMediaUrlsRepo;
import com.springboot.scm.services.SocialMediaUrlsService;

@Controller
@RequestMapping("/reporter")
public class ReporterController {

    private  EmployeeService employeeService;
    
    private  SocialMediaUrlsRepo socialMediaUrlsRepo;
    
    private SocialMediaUrlsService socialMediaUrlsService;

    public ReporterController(
            EmployeeService employeeService,
            SocialMediaUrlsService socialMediaUrlsService,
            SocialMediaUrlsRepo socialMediaUrlsRepo) {
    	this.socialMediaUrlsService=socialMediaUrlsService;
        this.employeeService = employeeService;
        this.socialMediaUrlsRepo = socialMediaUrlsRepo;
    }

    
    // =====================================================
    // GET LOGGED-IN WRITER
    // =====================================================

    private EmployeeDetails getReporter(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Reporter is not authenticated");
        }

        return employeeService.getEmployeeByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Reporter employee not found"));
    }
    
    // ==============================================
    // REPORTER DASHBOARD
    // GET /production/reporter/dashboard
    // ==============================================

    @GetMapping("/dashboard")
    public String reporterDashboard(
            Authentication authentication,
            Model model) {

        // Get logged-in reporter

        EmployeeDetails reporter = getReporter(authentication);

        String employeeId = reporter.getEmployeeId();

        // Reporter information

     // =====================================================
     // MEDIA COUNTS
     // =====================================================

     model.addAttribute("youtubePosts",
             socialMediaUrlsRepo
                     .countByEmployee_EmployeeIdAndYoutubeLinkIsNotNullAndYoutubeLinkNot(
                             employeeId, ""));

     model.addAttribute("sortYoutubePosts",
             socialMediaUrlsRepo
                     .countByEmployee_EmployeeIdAndYoutubeSortLinkIsNotNullAndYoutubeSortLinkNot(
                             employeeId, ""));

     model.addAttribute("otherPosts",
             socialMediaUrlsRepo
                     .countByEmployee_EmployeeIdAndOtherLinkIsNotNullAndOtherLinkNot(
                             employeeId, ""));

     model.addAttribute("instagramSortPosts",
             socialMediaUrlsRepo
                     .countByEmployee_EmployeeIdAndInstagramSortLinkIsNotNullAndInstagramSortLinkNot(
                             employeeId, ""));

     model.addAttribute("facebookSortPosts",
             socialMediaUrlsRepo
                     .countByEmployee_EmployeeIdAndFacebookSortLinkIsNotNullAndFacebookSortLinkNot(
                             employeeId, ""));

     model.addAttribute("emergencyVideoPosts",
             socialMediaUrlsRepo
                     .countByEmployee_EmployeeIdAndEmergencyVideoIsNotNullAndEmergencyVideoNot(
                             employeeId, ""));
        
        model.addAttribute("loggedInEmployee", reporter);

        // Total posts uploaded by this reporter
        model.addAttribute(
                "totalSocialPosts",
                socialMediaUrlsRepo
                        .countByEmployee_EmployeeId(employeeId)
        );

        // Latest 10 posts uploaded by this reporter
        model.addAttribute(
                "recentSocialPosts",
                socialMediaUrlsRepo
                        .findTop10ByEmployee_EmployeeIdOrderByDateTimeDesc(
                                employeeId)
        );

        return "productionTeam/reporter/dashboard";
    }


@GetMapping("/employeePosts")
public String myPosts(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "") String keyword,
      Authentication authentication,
      Model model) {

  EmployeeDetails employee =
          getReporter(authentication);

  Page<SocialMediaUrls> socialMediaPage;

  PageRequest pageable = PageRequest.of(
          page,
          size,
          Sort.by("dateTime").descending()
  );

  if (keyword != null && !keyword.trim().isEmpty()) {

	  socialMediaPage = socialMediaUrlsService.searchEmployeePosts(
              employee.getEmployeeId(),
              keyword.trim(),
              pageable
      );

  } else {

	  socialMediaPage = socialMediaUrlsService.getPostsByEmployee(
              employee.getEmployeeId(),
              pageable
      );
  }

  model.addAttribute("socialMediaPage", socialMediaPage);
  model.addAttribute("keyword", keyword);
  model.addAttribute("currentPage", page);
  model.addAttribute("totalPages", socialMediaPage.getTotalPages());
  model.addAttribute("totalItems", socialMediaPage.getTotalElements());

  model.addAttribute(
          "totalSocialPosts",
          socialMediaUrlsService.getEmployeePostCount(
                  employee.getEmployeeId()
          )
  );

//  return "employee/social-media/list";
  return"editor/complainVideos";
}


}

//package com.springboot.scm.employeeController;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.UUID;
//
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Sort;
//import org.springframework.security.core.Authentication;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.validation.BindingResult;
//import org.springframework.web.bind.WebDataBinder;
//import org.springframework.web.bind.annotation.*;
//
//import com.springboot.scm.employeeEntities.EmployeeDetails;
//import com.springboot.scm.employeeServices.EmployeeService;
//import com.springboot.scm.entities.SocialMediaUrls;
//import com.springboot.scm.services.SocialMediaUrlsService;
//
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//
//@Controller
//@RequestMapping("/employee/social-media")
//@RequiredArgsConstructor
//public class ReporterController {
//
//	
//    private  SocialMediaUrlsService socialMediaUrlsService;
//    
//    private  EmployeeService employeeService;
//
//    // =========================================
//    // PROTECT SERVER-MANAGED FIELDS
//    // =========================================
//
//    @InitBinder("socialMediaUrls")
//    public void initBinder(WebDataBinder binder) {
//
//        binder.setDisallowedFields(
//            "id",
//            "employee",
//            "postedBy",
//            "registerDate",
//            "dateTime"
//        );
//    }
//
//    // =========================================
//    // GET LOGGED-IN EMPLOYEE
//    // =========================================
//
//    private EmployeeDetails getLoggedInEmployee(
//            Authentication authentication) {
//
//        String email = authentication.getName();
//
//        return employeeService.getEmployeeByEmail(email)
//                .orElseThrow(() ->
//                    new RuntimeException("Employee not found"));
//    }
//
//    // =========================================
//    // MY SOCIAL MEDIA POSTS
//    // GET /employee/social-media
//    // =========================================
//
//    @GetMapping
//    public String myPosts(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(defaultValue = "") String keyword,
//            Authentication authentication,
//            Model model) {
//
//        EmployeeDetails employee =
//                getLoggedInEmployee(authentication);
//
//        Page<SocialMediaUrls> posts;
//
//        PageRequest pageable = PageRequest.of(
//                page,
//                size,
//                Sort.by("dateTime").descending()
//        );
//
//        if (keyword != null && !keyword.trim().isEmpty()) {
//
//            posts = socialMediaUrlsService.searchEmployeePosts(
//                    employee.getEmployeeId(),
//                    keyword.trim(),
//                    pageable
//            );
//
//        } else {
//
//            posts = socialMediaUrlsService.getPostsByEmployee(
//                    employee.getEmployeeId(),
//                    pageable
//            );
//        }
//
//        model.addAttribute("posts", posts);
//        model.addAttribute("keyword", keyword);
//        model.addAttribute("currentPage", page);
//        model.addAttribute("totalPages", posts.getTotalPages());
//        model.addAttribute("totalItems", posts.getTotalElements());
//
//        model.addAttribute(
//                "totalSocialPosts",
//                socialMediaUrlsService.getEmployeePostCount(
//                        employee.getEmployeeId()
//                )
//        );
//
//        return "employee/social-media/list";
//    }
//
//    // =========================================
//    // ADD POST FORM
//    // GET /employee/social-media/add
//    // =========================================
//
//    @GetMapping("/add")
//    public String addPostForm(Model model) {
//
//        model.addAttribute(
//                "socialMediaUrls",
//                new SocialMediaUrls()
//        );
//
//        model.addAttribute("pageTitle", "Add Social Media Post");
//
//        return "employee/social-media/add";
//    }
//
//    // =========================================
//    // SAVE NEW POST
//    // POST /employee/social-media/save
//    // =========================================
//
//    @PostMapping("/save")
//    public String savePost(
//            @Valid @ModelAttribute("socialMediaUrls")
//                    SocialMediaUrls socialMediaUrls,
//            BindingResult bindingResult,
//            Authentication authentication,
//            Model model) {
//
//        if (bindingResult.hasErrors()) {
//
//            model.addAttribute("pageTitle", "Add Social Media Post");
//
//            return "employee/social-media/add";
//        }
//
//        EmployeeDetails employee =
//                getLoggedInEmployee(authentication);
//
//        socialMediaUrls.setId(
//                UUID.randomUUID().toString()
//        );
//
//        socialMediaUrls.setEmployee(employee);
//
//        socialMediaUrls.setPostedBy(employee.getName());
//
//        socialMediaUrls.setRegisterDate(LocalDate.now());
//
//        socialMediaUrls.setDateTime(LocalDateTime.now());
//
//        socialMediaUrlsService.save(socialMediaUrls);
//
//        return "redirect:/employee/social-media?success=added";
//    }
//
//    // =========================================
//    // EDIT POST FORM
//    // GET /employee/social-media/edit/{id}
//    // =========================================
//
//    @GetMapping("/edit/{id}")
//    public String editPost(
//            @PathVariable String id,
//            Authentication authentication,
//            Model model) {
//
//        EmployeeDetails employee =
//                getLoggedInEmployee(authentication);
//
//        SocialMediaUrls post =
//                socialMediaUrlsService.getByIdAndEmployee(
//                        id,
//                        employee.getEmployeeId()
//                );
//
//        model.addAttribute("socialMediaUrls", post);
//
//        model.addAttribute("pageTitle", "Edit Social Media Post");
//
//        return "employee/social-media/edit";
//    }
//
//    // =========================================
//    // UPDATE POST
//    // POST /employee/social-media/update/{id}
//    // =========================================
//
//    @PostMapping("/update/{id}")
//    public String updatePost(
//            @PathVariable String id,
//            @ModelAttribute("socialMediaUrls")
//                    SocialMediaUrls form,
//            Authentication authentication,
//            Model model) {
//
//        EmployeeDetails employee =
//                getLoggedInEmployee(authentication);
//
//        SocialMediaUrls existing =
//                socialMediaUrlsService.getByIdAndEmployee(
//                        id,
//                        employee.getEmployeeId()
//                );
//
//        // Update only allowed content fields
//
//        existing.setAddress(form.getAddress());
//
//        existing.setSubject(form.getSubject());
//
//        existing.setYoutubeEmbedLink(
//                form.getYoutubeEmbedLink());
//
//        existing.setYoutubeSortEmbedLink(
//                form.getYoutubeSortEmbedLink());
//
//        existing.setYoutubeThumbnailLink(
//                form.getYoutubeThumbnailLink());
//
//        existing.setYoutubeSortThumbnailLink(
//                form.getYoutubeSortThumbnailLink());
//
//        existing.setYoutubeLink(
//                form.getYoutubeLink());
//
//        existing.setInstagramSortLink(
//                form.getInstagramSortLink());
//
//        existing.setFacebookSortLink(
//                form.getFacebookSortLink());
//
//        existing.setYoutubeSortLink(
//                form.getYoutubeSortLink());
//
//        existing.setEmergencyVideo(
//                form.getEmergencyVideo());
//
//        existing.setMediaType(form.getMediaType());
//
//        // Preserve original ownership and registration date
//        socialMediaUrlsService.save(existing);
//
//        return "redirect:/employee/social-media?success=updated";
//    }
//
//    // =========================================
//    // DELETE POST
//    // POST /employee/social-media/delete/{id}
//    // =========================================
//
//    @PostMapping("/delete/{id}")
//    public String deletePost(
//            @PathVariable String id,
//            Authentication authentication) {
//
//        EmployeeDetails employee =
//                getLoggedInEmployee(authentication);
//
//        SocialMediaUrls existing =
//                socialMediaUrlsService.getByIdAndEmployee(
//                        id,
//                        employee.getEmployeeId()
//                );
//
//        socialMediaUrlsService.delete(existing.getId());
//
//        return "redirect:/employee/social-media?success=deleted";
//    }
//}
