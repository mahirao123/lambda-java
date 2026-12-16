
package com.springboot.scm.controllers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeRepositories.EmployeeRepo;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.entities.Article;
import com.springboot.scm.entities.NewsAssignment;
import com.springboot.scm.enums.ArticleApprovalStatus;
import com.springboot.scm.enums.AssignmentStatus;
import com.springboot.scm.repositories.ArticleRepository;
import com.springboot.scm.repositories.ContentCategoryRepository;

import com.springboot.scm.repositories.NewsAssignmentRepository;
import com.springboot.scm.services.NewsManagerService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/newsManager")
@RequiredArgsConstructor
public class NewsManagerController {

	@Autowired
    private  NewsManagerService newsManagerService;
	
	@Autowired
    private  ArticleRepository articleRepository;
	
	@Autowired
    private  EmployeeRepo employeeRepo;
	
    @Autowired
    private EmployeeService employeeService;
	@Autowired
    private  NewsAssignmentRepository assignmentRepository;
	
	@Autowired
    private  ContentCategoryRepository categoryRepository;

    // =========================================================
    // COMMON PAGINATION
    // =========================================================

    private Pageable pageRequest(int page) {
        return PageRequest.of(Math.max(page, 0), 20);
    }

    private void addArticlePage(
            Model model,
            Page<Article> articles,
            String title) {

        model.addAttribute("articles", articles);
        model.addAttribute("pageTitle", title);
        model.addAttribute("currentPage", articles.getNumber());
        model.addAttribute("totalPages", articles.getTotalPages());
        model.addAttribute("totalItems", articles.getTotalElements());
    }

    // =========================================================
    // DASHBOARD
    // =========================================================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        model.addAttribute("totalArticles",
                articleRepository.count());

        model.addAttribute("publishedArticles",
                articleRepository.countByStatus("PUBLISHED"));

        model.addAttribute("pendingArticles",
                articleRepository.countByApprovalStatus(
                        ArticleApprovalStatus.PENDING));
        
        model.addAttribute("changeRequestArticles",
        		articleRepository.countByApprovalStatus(
        				ArticleApprovalStatus.CHANGES_REQUESTED));
        
        model.addAttribute("approvedArticles",
        		articleRepository.countByApprovalStatus(
        				ArticleApprovalStatus.APPROVED));
        
        model.addAttribute("rejectedArticles",
        		articleRepository.countByApprovalStatus(
        				ArticleApprovalStatus.REJECTED));

        model.addAttribute("draftArticles",
                articleRepository.countByStatus("DRAFT"));

        model.addAttribute("scheduledArticles",
                articleRepository.countByStatus("SCHEDULED"));

        model.addAttribute("totalNewsViews",
                articleRepository.getTotalNewsViews());

        model.addAttribute("totalReporters",
                employeeRepo.findByRoleIgnoreCaseAndEnabledTrue(
                        "ROLE_Reporter").size());

        model.addAttribute("totalEditors",
                employeeRepo.findByRoleIgnoreCaseAndEnabledTrue(
                        "ROLE_Editor").size());

        model.addAttribute("notificationCount",
                articleRepository.countByApprovalStatus(
                        ArticleApprovalStatus.PENDING));

        model.addAttribute("recentArticles",
                articleRepository.findAllByOrderByCreatedAtDesc(
                        PageRequest.of(0, 5)).getContent());

        model.addAttribute("pendingArticleList",
                articleRepository.findByApprovalStatusOrderByCreatedAtDesc(
                        ArticleApprovalStatus.PENDING,
                        PageRequest.of(0, 5)).getContent());

        return "newsManager/dashboard";
    }

    // =========================================================
    // ALL ARTICLES
    // =========================================================

 @GetMapping("/articles")
public String articles(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        Model model) {

    Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.DESC, "createdAt")
    );

    Page<Article> articlePage =
            articleRepository.findByStatusNotIgnoreCase(
                    "DRAFT",
                    pageable
            );

    model.addAttribute("articles", articlePage);
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", articlePage.getTotalPages());
    model.addAttribute("totalItems", articlePage.getTotalElements());
    model.addAttribute("pageTitle", "Articles");

 
    return "newsManager/article-list";
}    
    

    // =========================================================
    // PENDING APPROVAL
    // =========================================================

    @GetMapping("/pending-articles")
    public String pendingArticles(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        addArticlePage(
                model,
                newsManagerService.getPendingArticles(pageRequest(page)),
                "Pending Approval");

        return "newsManager/article-list";
    }

    
    // =========================================================
    // CHANGE REQUEST
    // =========================================================  
    @GetMapping("/change-request-articles")
    public String changeRequestArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Article> articles =
                newsManagerService.getchangeRequestArticles(pageable);

        model.addAttribute("articles", articles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articles.getTotalPages());
        model.addAttribute("totalItems", articles.getTotalElements());
        model.addAttribute("pageTitle", "Change Request Articles");

        return "newsManager/article-list";
    }
    
    // =========================================================
    //  APPROVED APPROVAL
    // =========================================================
    @GetMapping("/approved-articles")
    public String approvedArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Article> articles =
                newsManagerService.getApprovalArticles(pageable);

        model.addAttribute("articles", articles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articles.getTotalPages());
        model.addAttribute("totalItems", articles.getTotalElements());
        model.addAttribute("pageTitle", "Approved Articles");

        return "newsManager/article-list";
    }
    
    // =========================================================
    // REJECTED APPROVAL
    // =========================================================
    @GetMapping("/rejected-articles")
    public String rejectedArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Article> articles =
                newsManagerService.getRejectedArticles(pageable);

        model.addAttribute("articles", articles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articles.getTotalPages());
        model.addAttribute("totalItems", articles.getTotalElements());
        model.addAttribute("pageTitle", "Rejected Articles");

        return "newsManager/article-list";
    }
    
    // =========================================================
    // PUBLISHED ARTICLES
    // =========================================================

    @GetMapping("/published-articles")
    public String publishedArticles(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        addArticlePage(
                model,
                newsManagerService.getPublishedArticles(pageRequest(page)),
                "Published News");

        return "newsManager/article-list";
    }

    // =========================================================
    // SCHEDULED ARTICLES
    // =========================================================

    @GetMapping("/scheduled-articles")
    public String scheduledArticles(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        addArticlePage(
                model,
                newsManagerService.getScheduledArticles(pageRequest(page)),
                "Scheduled News");

        return "newsManager/article-list";
    }

    // =========================================================
    // BREAKING NEWS
    // =========================================================

    @GetMapping("/breaking-news")
    public String breakingNews(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        addArticlePage(
                model,
                newsManagerService.getBreakingArticles(pageRequest(page)),
                "Breaking News");

        return "newsManager/article-list";
    }

    @PostMapping("/articles/{id}/breaking")
    public String toggleBreaking(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        newsManagerService.toggleBreakingNews(id);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Breaking news status updated.");

        return "redirect:/newsManager/breaking-news";
    }

    // =========================================================
    // ARTICLE REVIEW
    // =========================================================

    @GetMapping("/articles/{id}")
    public String viewArticle(
            @PathVariable Long id,
            Model model) {

        Article article = articleRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Article not found"));

        model.addAttribute("article", article);

        return "newsManager/article-view";
    }

    @PostMapping("/articles/{id}/approve")
    public String approveArticle(Authentication authentication,
            @PathVariable Long id,
            @AuthenticationPrincipal EmployeeDetails manager,
            RedirectAttributes redirectAttributes) {
    	
    	String email = authentication.getName();

    	EmployeeDetails loggedInEmployee =
    	        employeeService.getEmployeeByEmail(email)
    	                .orElseThrow(() ->
    	                        new RuntimeException("Employee not found"));
    	
    	String employeeName = loggedInEmployee.getName();

    	

        try {
        	 Article article =    newsManagerService.approveArticle(id, manager);
             article.setReviewedBy(employeeName);
             articleRepository.save(article);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Article approved successfully."
            );

        } catch (IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

      
        return "redirect:/newsManager/approved-articles";
    }

    @PostMapping("/articles/{id}/request-changes")
    public String requestChanges(Authentication authentication,
            @PathVariable Long id,
            @RequestParam String remarks,
        
            RedirectAttributes redirectAttributes) {

    	String email = authentication.getName();

    	EmployeeDetails loggedInEmployee =
    	        employeeService.getEmployeeByEmail(email)
    	                .orElseThrow(() ->
    	                        new RuntimeException("Employee not found"));
    	
    	String employeeName = loggedInEmployee.getName();
    	
        Article article = newsManagerService.requestChanges(id, remarks);
        article.setReviewedBy(employeeName);
        articleRepository.save(article);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Changes requested successfully.");

        return "redirect:/newsManager/change-request-articles";
    }

    @PostMapping("/articles/{id}/reject")
    public String rejectArticle(
    		Authentication authentication,
            @PathVariable Long id,
            @RequestParam String remarks,
           
            RedirectAttributes redirectAttributes) {

    	String email = authentication.getName();

    	EmployeeDetails loggedInEmployee =
    	        employeeService.getEmployeeByEmail(email)
    	                .orElseThrow(() ->
    	                        new RuntimeException("Employee not found"));
    	
    	String employeeName = loggedInEmployee.getName();
    	
        Article article = newsManagerService.rejectArticle(id, remarks);
        article.setReviewedBy(employeeName);
        articleRepository.save(article);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Article rejected.");

        return "redirect:/newsManager/rejected-articles";
    }

    // =========================================================
    // PUBLISH AND SCHEDULE
    // =========================================================

    @PostMapping("/articles/{id}/publish")
    public String publishArticle(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        newsManagerService.publishArticle(id);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Article published successfully.");

        return "redirect:/newsManager/published-articles";
    }

    @PostMapping("/articles/{id}/schedule")
    public String scheduleArticle(
            @PathVariable Long id,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime scheduledAt,
            RedirectAttributes redirectAttributes) {

        newsManagerService.scheduleArticle(id, scheduledAt);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Article scheduled successfully.");

        return "redirect:/newsManager/scheduled-articles";
    }

    // =========================================================
    // REPORTERS
    // =========================================================

    @GetMapping("/reporters")
    public String reporters(Model model) {

        model.addAttribute("employees",
                employeeRepo.findByRoleIgnoreCase("ROLE_Reporter"));

        model.addAttribute("pageTitle", "Reporters");

        return "newsManager/team-list";
    }

    // =========================================================
    // EDITORS
    // =========================================================

    @GetMapping("/editors")
    public String editors(Model model) {

        model.addAttribute("employees",
                employeeRepo.findByRoleIgnoreCase("ROLE_Editor"));

        model.addAttribute("pageTitle", "Editors");

        return "newsManager/team-list";
    }

    // =========================================================
    // ASSIGNMENTS
    // =========================================================

    @GetMapping("/assignments")
    public String assignments(Model model) {

        model.addAttribute("assignments",
                assignmentRepository.findAllByOrderByAssignedAtDesc());

        model.addAttribute("pageTitle", "News Assignments");

        return "newsManager/assignments";
    }

    @GetMapping("/assignments/add")
    public String assignmentForm(Model model) {

        model.addAttribute("reporters",
                employeeRepo.findByRoleIgnoreCaseAndEnabledTrue(
                        "ROLE_Reporter"));

        return "newsManager/assignment-form";
    }

    @PostMapping("/assignments/save")
    public String saveAssignment(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String location,
            @RequestParam String reporterId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime deadline,
            @AuthenticationPrincipal EmployeeDetails manager,
            RedirectAttributes redirectAttributes) {

        EmployeeDetails reporter = employeeRepo.findById(reporterId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reporter not found"));

        if (!"ROLE_Reporter".equalsIgnoreCase(reporter.getRole())
                || !reporter.isEnabled()) {
            throw new IllegalArgumentException(
                    "Select an active reporter.");
        }

        if (deadline == null || !deadline.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Assignment deadline must be in the future.");
        }

        NewsAssignment assignment = NewsAssignment.builder()
                .title(title)
                .description(description)
                .location(location)
                .reporter(reporter)
                .assignedBy(manager)
                .assignedAt(LocalDateTime.now())
                .deadline(deadline)
                .status(AssignmentStatus.ASSIGNED)
                .build();

        assignmentRepository.save(assignment);

        redirectAttributes.addFlashAttribute(
                "successMessage", "News assignment created.");

        return "redirect:/newsManager/assignments";
    }

    // =========================================================
    // CATEGORIES
    // =========================================================

    @GetMapping("/categories")
    public String categories(Model model) {

        model.addAttribute("categories",
                categoryRepository.findAllByOrderByDateAsc());

        model.addAttribute("pageTitle", "News Categories");

        return "newsManager/categories";
    }

    // =========================================================
    // EPAPER
    // =========================================================

    @GetMapping("/epaper")
    public String epaper(Model model) {

        model.addAttribute("categories",
                categoryRepository.findAllByOrderByDateAsc());

        model.addAttribute("pageTitle", "ePaper Management");

        return "newsManager/epaper";
    }

    // =========================================================
    // MEDIA LIBRARY
    // =========================================================

    @GetMapping("/media")
    public String media(Model model) {

        List<Article> mediaArticles = articleRepository.findAll()
                .stream()
                .filter(a ->
                        (a.getImageUrl() != null
                                && !a.getImageUrl().isBlank())
                        || (a.getMainFrameImageUrl() != null
                                && !a.getMainFrameImageUrl().isBlank())
                        || (a.getMainUrl() != null
                                && !a.getMainUrl().isBlank()))
                .toList();

        model.addAttribute("mediaArticles", mediaArticles);
        model.addAttribute("pageTitle", "Media Library");

        return "newsManager/media";
    }

    // =========================================================
    // ANALYTICS
    // =========================================================

    @GetMapping("/analytics")
    public String analytics(Model model) {

        LocalDateTime start = LocalDate.now()
                .withDayOfMonth(1).atStartOfDay();

        LocalDateTime end = LocalDate.now()
                .atTime(LocalTime.MAX);

        model.addAttribute("totalArticles",
                articleRepository.count());

        model.addAttribute("publishedArticles",
                articleRepository.countByStatus("PUBLISHED"));

        model.addAttribute("pendingArticles",
                articleRepository.countByApprovalStatus(
                        ArticleApprovalStatus.PENDING));

        model.addAttribute("totalViews",
                articleRepository.getTotalNewsViews());

        model.addAttribute("monthlyPublished",
                articleRepository.countByStatusAndPublishedAtBetween(
                        "PUBLISHED", start, end));

        model.addAttribute("breakingCount",
                articleRepository.countByBreakingNewsTrue());

        return "newsManager/analytics";
    }

    // =========================================================
    // REPORTS
    // =========================================================

    @GetMapping("/reports")
    public String reports(Model model) {

        model.addAttribute("totalArticles",
                articleRepository.count());

        model.addAttribute("publishedArticles",
                articleRepository.countByStatus("PUBLISHED"));

        model.addAttribute("draftArticles",
                articleRepository.countByStatus("DRAFT"));

        model.addAttribute("scheduledArticles",
                articleRepository.countByStatus("SCHEDULED"));

        model.addAttribute("totalViews",
                articleRepository.getTotalNewsViews());

        model.addAttribute("monthlyPublished",
                articleRepository.countByStatusAndPublishedAtBetween(
                        "PUBLISHED",
                        LocalDate.now().withDayOfMonth(1).atStartOfDay(),
                        LocalDate.now().atTime(LocalTime.MAX)));

        return "newsManager/reports";
    }
    

 // =========================================================
 // NEWS MANAGER NOTIFICATIONS
 // GET /newsManager/notifications
 // =========================================================

 @GetMapping("/notifications")
 public String notifications(Model model) {

     // Page information
     model.addAttribute("pageTitle", "Notifications");

     // Temporary notification data
     // Replace with database notifications when Notification entity
     // and service are implemented.

     List<Map<String, Object>> notifications = new ArrayList<>();

     Map<String, Object> notification1 = new HashMap<>();
     notification1.put("title", "New Article Submitted");
     notification1.put("message",
             "A reporter has submitted an article for your review.");
     notification1.put("type", "ARTICLE");
     notification1.put("time", "Recently");
     notification1.put("read", false);
     notifications.add(notification1);

     Map<String, Object> notification2 = new HashMap<>();
     notification2.put("title", "Article Approval Required");
     notification2.put("message",
             "An article is waiting for manager approval.");
     notification2.put("type", "APPROVAL");
     notification2.put("time", "Today");
     notification2.put("read", false);
     notifications.add(notification2);

     Map<String, Object> notification3 = new HashMap<>();
     notification3.put("title", "Reporter Assignment");
     notification3.put("message",
             "A new news assignment has been created.");
     notification3.put("type", "ASSIGNMENT");
     notification3.put("time", "Yesterday");
     notification3.put("read", true);
     notifications.add(notification3);

     model.addAttribute("notifications", notifications);

     long unreadCount = notifications.stream()
             .filter(n -> Boolean.FALSE.equals(n.get("read")))
             .count();

     model.addAttribute("unreadCount", unreadCount);
     model.addAttribute("totalNotifications", notifications.size());

     return "newsManager/notifications";
 }

}
