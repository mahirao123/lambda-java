
package com.springboot.scm.services.impl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.Article;
import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.enums.ArticleApprovalStatus;
import com.springboot.scm.repositories.ArticleRepository;
import com.springboot.scm.services.NewsManagerService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class NewsManagerServiceImpl implements NewsManagerService {

	@Autowired
    private  ArticleRepository articleRepository;

    private Article findArticle(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Article not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Article> getAllArticles(Pageable pageable) {
        return articleRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Article> getPendingArticles(Pageable pageable) {
        return articleRepository.findByApprovalStatusOrderByCreatedAtDesc(
                ArticleApprovalStatus.PENDING, pageable);
    }

	@Override
	public Page<Article> getchangeRequestArticles(Pageable pageable) {
		
        return articleRepository.findByApprovalStatusOrderByCreatedAtDesc(
                ArticleApprovalStatus.CHANGES_REQUESTED, pageable);
	}

	@Override
	public Page<Article> getApprovalArticles(Pageable pageable) {

        return articleRepository.findByApprovalStatusOrderByCreatedAtDesc(
                ArticleApprovalStatus.APPROVED, pageable);
	}

	@Override
	public Page<Article> getRejectedArticles(Pageable pageable) {
		
        return articleRepository.findByApprovalStatusOrderByCreatedAtDesc(
                ArticleApprovalStatus.REJECTED, pageable);
	}
    
    @Override
    @Transactional(readOnly = true)
    public Page<Article> getPublishedArticles(Pageable pageable) {
        return articleRepository.findByStatusOrderByPublishedAtDesc(
                "PUBLISHED", pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Article> getScheduledArticles(Pageable pageable) {
        return articleRepository
                .findByStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
                        "SCHEDULED", LocalDateTime.now(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Article> getBreakingArticles(Pageable pageable) {
        return articleRepository.findByBreakingNewsTrueOrderByUpdatedAtDesc(
                pageable);
    }

@Transactional
@Override
public Article approveArticle(Long id, EmployeeDetails reviewer) {

    Article article = articleRepository.findById(id)
            .orElseThrow(() ->
                    new RuntimeException("Article not found with id: " + id));

    if (article.getApprovalStatus() != ArticleApprovalStatus.PENDING) {
        throw new IllegalStateException(
                "Only pending articles can be approved. Current status: "
                + article.getApprovalStatus()
        );
    }

    article.setApprovalStatus(ArticleApprovalStatus.APPROVED);
    article.setReviewedAt(LocalDateTime.now());
    
    article.setReviewRemarks("Article approved successfully.");

    return articleRepository.save(article);
}
    @Override
    public Article requestChanges(Long id, String remarks) {

        Article article = findArticle(id);

        if (remarks == null || remarks.isBlank()) {
            throw new IllegalArgumentException(
                    "Please provide the changes required.");
        }

        article.setApprovalStatus(
                ArticleApprovalStatus.CHANGES_REQUESTED);

        article.setReviewRemarks(remarks);
        article.setReviewedAt(LocalDateTime.now());

        return articleRepository.save(article);
    }

    @Override
    public Article rejectArticle(Long id, String remarks) {

        Article article = findArticle(id);

        if (remarks == null || remarks.isBlank()) {
            throw new IllegalArgumentException(
                    "Rejection remarks are required.");
        }

        article.setApprovalStatus(ArticleApprovalStatus.REJECTED);
        article.setReviewRemarks(remarks);
        article.setReviewedAt(LocalDateTime.now());

        return articleRepository.save(article);
    }

    @Override
    public Article publishArticle(Long id) {

        Article article = findArticle(id);

        if (article.getApprovalStatus() != ArticleApprovalStatus.APPROVED) {
            throw new IllegalStateException(
                    "Article must be approved before publishing.");
        }

        LocalDateTime now = LocalDateTime.now();

        article.setStatus("PUBLISHED");
        article.setPublishedAt(now);
        article.setScheduledAt(null);
        article.setUpdatedAt(now);

        return articleRepository.save(article);
    }

    @Override
    public Article scheduleArticle(Long id, LocalDateTime dateTime) {

        Article article = findArticle(id);

        if (article.getApprovalStatus() != ArticleApprovalStatus.APPROVED) {
            throw new IllegalStateException(
                    "Article must be approved before scheduling.");
        }

        if (dateTime == null || !dateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Scheduled date must be in the future.");
        }

        article.setStatus("SCHEDULED");
        article.setScheduledAt(dateTime);
        article.setUpdatedAt(LocalDateTime.now());

        return articleRepository.save(article);
    }

    @Override
    public Article toggleBreakingNews(Long id) {

        Article article = findArticle(id);

        article.setBreakingNews(
                !Boolean.TRUE.equals(article.getBreakingNews()));

        article.setUpdatedAt(LocalDateTime.now());

        return articleRepository.save(article);
    }


}
