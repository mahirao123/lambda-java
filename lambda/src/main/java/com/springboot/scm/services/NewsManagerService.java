
package com.springboot.scm.services;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.entities.Article;
import com.springboot.scm.enums.ArticleApprovalStatus;

public interface NewsManagerService {

    Page<Article> getAllArticles(Pageable pageable);

    Page<Article> getPendingArticles(Pageable pageable);
    
    Page<Article> getchangeRequestArticles(Pageable pageable);
    
    Page<Article> getApprovalArticles(Pageable pageable);
    
    Page<Article> getRejectedArticles(Pageable pageable);

    Page<Article> getPublishedArticles(Pageable pageable);

    Page<Article> getScheduledArticles(Pageable pageable);

    Page<Article> getBreakingArticles(Pageable pageable);

    Article approveArticle(Long id, EmployeeDetails reviewer);

    Article requestChanges(Long id, String remarks);

    Article rejectArticle(Long id, String remarks);

    Article publishArticle(Long id);

    Article scheduleArticle(Long id, LocalDateTime dateTime);

    Article toggleBreakingNews(Long id);

}

