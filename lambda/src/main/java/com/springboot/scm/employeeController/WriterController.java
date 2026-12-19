package com.springboot.scm.employeeController;


import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.entities.Article;
import com.springboot.scm.enums.ArticleApprovalStatus;
import com.springboot.scm.repositories.ArticleRepository;
import com.springboot.scm.services.ArticleService;

@Controller
@RequestMapping("/writer")
public class WriterController {

	
    private  ArticleRepository articleRepository;
    
    private ArticleService articleService;
    
    private  EmployeeService employeeService;

    public WriterController(
    		ArticleService articleService,
            ArticleRepository articleRepository,
            EmployeeService employeeService) {
    	this.articleService=articleService;
        this.articleRepository = articleRepository;
        this.employeeService = employeeService;
    }

    // =====================================================
    // GET LOGGED-IN WRITER
    // =====================================================

    private EmployeeDetails getWriter(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("writer is not authenticated");
        }

        return employeeService.getEmployeeByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("writer employee not found"));
    }

    // =====================================================
    // DASHBOARD
    // GET /production/writer/dashboard
    // =====================================================

    @GetMapping("/dashboard")
    public String reporterDashboard(
            Authentication authentication,
            Model model) {

        EmployeeDetails writer = getWriter(authentication);

        long totalArticles =
                articleRepository.countByAuthor(writer);

        long draftArticles =
                articleRepository.countByAuthorAndStatus(
                		writer, "DRAFT");

        long pendingArticles =
                articleRepository.countByAuthorAndApprovalStatus(
                		writer, ArticleApprovalStatus.PENDING);

        long approvedArticles =
                articleRepository.countByAuthorAndApprovalStatus(
                		writer, ArticleApprovalStatus.APPROVED);

        long changesRequestedArticles =
                articleRepository.countByAuthorAndApprovalStatus(
                		writer, ArticleApprovalStatus.CHANGES_REQUESTED);

        long rejectedArticles =
                articleRepository.countByAuthorAndApprovalStatus(
                		writer, ArticleApprovalStatus.REJECTED);

        long publishedArticles =
                articleRepository.countByAuthorAndStatus(
                		writer, "PUBLISHED");

        List<Article> recentArticles =
                articleRepository.findByAuthor(writer);

        model.addAttribute("loggedInEmployee", writer);

        model.addAttribute("totalArticles", totalArticles);
        model.addAttribute("draftArticles", draftArticles);
        model.addAttribute("pendingArticles", pendingArticles);
        model.addAttribute("approvedArticles", approvedArticles);
        model.addAttribute("changesRequestedArticles", changesRequestedArticles);
        model.addAttribute("rejectedArticles", rejectedArticles);
        model.addAttribute("publishedArticles", publishedArticles);

        model.addAttribute(
                "recentArticles",
                recentArticles.stream().limit(5).toList()
        );

        return "productionTeam/writer/dashboard";
    }

    // =====================================================
    // ALL MY ARTICLE
    // =====================================================

    @GetMapping("/articles")
    public String myArticles(
            Authentication authentication,
            Model model) {

        EmployeeDetails writer = getWriter(authentication);

        model.addAttribute("loggedInEmployee", writer);
        model.addAttribute(
                "articles",
                articleRepository.findByAuthor(writer)
        );

        model.addAttribute("pageTitle", "My Articles");
        model.addAttribute("pageDescription",
                "View and manage all your submitted articles.");

        return "productionTeam/writer/articles";
    }
    
    
    // =====================================================
    // Article ById ARTICLE
    // =====================================================
    @GetMapping("/article/{articleId}")
    public String myArticlesById(
    		@PathVariable("articleId")String articleId,
    		Model model) {

       model.addAttribute("article",articleService.getArticleByArticleId(articleId));
    	
    	return "productionTeam/writer/view-article";
    }

    // =====================================================
    // DRAFT ARTICLES
    // =====================================================

    @GetMapping("/drafts")
    public String draftArticles(
            Authentication authentication,
            Model model) {

        EmployeeDetails writer = getWriter(authentication);

        model.addAttribute("loggedInEmployee", writer);
        model.addAttribute(
                "articles",
                articleRepository.findByAuthorAndStatus(
                		writer, "DRAFT")
        );

        model.addAttribute("pageTitle", "Draft Articles");
        model.addAttribute("pageDescription",
                "Continue working on your saved articles.");

        return "productionTeam/writer/articles";
    }

    // =====================================================
    // PENDING ARTICLES
    // =====================================================

    @GetMapping("/pending")
    public String pendingArticles(
            Authentication authentication,
            Model model) {

        EmployeeDetails writer = getWriter(authentication);

        model.addAttribute("loggedInEmployee", writer);
        model.addAttribute(
                "articles",
                articleRepository.findByAuthorAndApprovalStatus(
                		writer, ArticleApprovalStatus.PENDING)
        );

        model.addAttribute("pageTitle", "Pending Approval");
        model.addAttribute("pageDescription",
                "Articles waiting for News Manager review.");

        return "productionTeam/writer/articles";
    }

    // =====================================================
    // CHANGES REQUESTED
    // =====================================================

    @GetMapping("/changes-requested")
    public String changesRequestedArticles(
            Authentication authentication,
            Model model) {

        EmployeeDetails writer = getWriter(authentication);

        model.addAttribute("loggedInEmployee", writer);
        model.addAttribute(
                "articles",
                articleRepository.findByAuthorAndApprovalStatus(
                		writer, ArticleApprovalStatus.CHANGES_REQUESTED)
        );

        model.addAttribute("pageTitle", "Changes Requested");
        model.addAttribute("pageDescription",
                "Review the manager's remarks and update your articles.");

        return "productionTeam/writer/articles";
    }

    // =====================================================
    // APPROVED ARTICLES
    // =====================================================

    @GetMapping("/approved")
    public String approvedArticles(
            Authentication authentication,
            Model model) {

        EmployeeDetails writer = getWriter(authentication);

        model.addAttribute("loggedInEmployee", writer);
        model.addAttribute(
                "articles",
                articleRepository.findByAuthorAndApprovalStatus(
                		writer, ArticleApprovalStatus.APPROVED)
        );

        model.addAttribute("pageTitle", "Approved Articles");
        model.addAttribute("pageDescription",
                "Articles approved and awaiting publication.");

        return "productionTeam/writer/articles";
    }

    // =====================================================
    // PUBLISHED ARTICLES
    // =====================================================

    @GetMapping("/published")
    public String publishedArticles(
            Authentication authentication,
            Model model) {

        EmployeeDetails writer = getWriter(authentication);

        model.addAttribute("loggedInEmployee", writer);
        model.addAttribute(
                "articles",
                articleRepository.findByAuthorAndStatus(
                		writer, "PUBLISHED")
        );

        model.addAttribute("pageTitle", "Published Articles");
        model.addAttribute("pageDescription",
                "Your articles currently published on Gen-Z CM.");

        return "productionTeam/writer/articles";
    }

    // =====================================================
    // REJECTED ARTICLES
    // =====================================================

    @GetMapping("/rejected")
    public String rejectedArticles(
            Authentication authentication,
            Model model) {

        EmployeeDetails writer = getWriter(authentication);

        model.addAttribute("loggedInEmployee", writer);
        model.addAttribute(
                "articles",
                articleRepository.findByAuthorAndApprovalStatus(
                		writer, ArticleApprovalStatus.REJECTED)
        );

        model.addAttribute("pageTitle", "Rejected Articles");
        model.addAttribute("pageDescription",
                "View articles rejected during editorial review.");

        return "productionTeam/writer/articles";
    }
}
