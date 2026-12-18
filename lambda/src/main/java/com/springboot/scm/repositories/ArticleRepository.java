
package com.springboot.scm.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.entities.Article;

import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.Modifying;


import com.springboot.scm.enums.ArticleApprovalStatus;

public interface ArticleRepository extends JpaRepository<Article, Long> {


    // =========================================================
    // FIND BY ARTICLE ID
    // =========================================================

    Optional<Article> findByArticleId(String articleId);


    // =========================================================
    // FIND BY SLUG
    // =========================================================

    Optional<Article> findBySlug(String slug);


    // =========================================================
    // CHECK SLUG
    // =========================================================

    boolean existsBySlug(String slug);


    // =========================================================
    // CHECK ARTICLE ID
    // =========================================================

    boolean existsByArticleId(String articleId);


    // =========================================================
    // FIND BY STATUS
    // =========================================================

    List<Article> findByStatusOrderByPublishedAtDesc(
            String status
    );


    // =========================================================
    // FIND BY CONTENT TYPE
    // =========================================================

    List<Article> findByContentTypeOrderByPublishedAtDesc(
            String contentType
    );


    // =========================================================
    // FIND BY SUBCATEGORY
    // =========================================================

    List<Article> findBySubCategoryIdOrderByPublishedAtDesc(
            Long subCategoryId
    );


    // =========================================================
    // FEATURED ARTICLES
    // =========================================================

    List<Article> findByFeaturedTrueAndStatusOrderByPublishedAtDesc(
            String status
    );


    // =========================================================
    // BREAKING NEWS
    // =========================================================

    List<Article> findByBreakingNewsTrueAndStatusOrderByPublishedAtDesc(
            String status
    );


    // =========================================================
    // SEARCH
    // =========================================================

    @Query("""
        SELECT a
        FROM Article a
        WHERE LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(a.shortDescription)
              LIKE LOWER(CONCAT('%', :keyword, '%'))
        ORDER BY a.publishedAt DESC
    """)
    List<Article> searchArticles(
            @Param("keyword") String keyword
    );
    
    
    



// =========================================================
// PAGINATION
// =========================================================

@EntityGraph(attributePaths = {"author", "subCategory"})
Page<Article> findAllByOrderByCreatedAtDesc(Pageable pageable);


// =========================================================
// PENDING APPROVAL
// =========================================================

@EntityGraph(attributePaths = {"author", "subCategory"})
Page<Article> findByApprovalStatusOrderByCreatedAtDesc(
        ArticleApprovalStatus approvalStatus,
        Pageable pageable);


// =========================================================
// PUBLISHED
// =========================================================

@EntityGraph(attributePaths = {"author", "subCategory"})
Page<Article> findByStatusOrderByPublishedAtDesc(
        String status,
        Pageable pageable);


// =========================================================
// SCHEDULED
// =========================================================

@EntityGraph(attributePaths = {"author", "subCategory"})
Page<Article> findByStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
        String status,
        LocalDateTime date,
        Pageable pageable);


// =========================================================
// BREAKING NEWS
// =========================================================

@EntityGraph(attributePaths = {"author", "subCategory"})
Page<Article> findByBreakingNewsTrueOrderByUpdatedAtDesc(
        Pageable pageable);

Page<Article> findByStatusNotIgnoreCase(
        String status,
        Pageable pageable
);

//All articles belonging to a reporter
List<Article> findByAuthor(EmployeeDetails author);



//Article lists
List<Article> findByAuthorAndStatus(
     EmployeeDetails author,
     String status
);

List<Article> findByAuthorAndApprovalStatus(
     EmployeeDetails author,
     ArticleApprovalStatus approvalStatus
);

// =========================================================
// ANALYTICS
// =========================================================

//Article counts
long countByAuthor(EmployeeDetails author);

long countByAuthorAndStatus(
     EmployeeDetails author,
     String status
);

long countByAuthorAndApprovalStatus(
     EmployeeDetails author,
     ArticleApprovalStatus approvalStatus
);
long countByStatus(String status);

long countByApprovalStatus(ArticleApprovalStatus approvalStatus);

long countByBreakingNewsTrue();


long countByStatusAndPublishedAtBetween(
        String status,
        LocalDateTime start,
        LocalDateTime end
);

@Query("SELECT COALESCE(SUM(a.viewCount), 0) FROM Article a")
Long getTotalNewsViews();


// =========================================================
// PUBLISHING
// =========================================================

@Modifying
@Query("""
    UPDATE Article a
    SET a.status = 'PUBLISHED',
        a.publishedAt = :publishedAt,
        a.updatedAt = :publishedAt,
        a.approvalStatus = :approvalStatus
    WHERE a.id = :id
""")
int publishArticle(
        @Param("id") Long id,
        @Param("publishedAt") LocalDateTime publishedAt,
        @Param("approvalStatus") ArticleApprovalStatus approvalStatus
);



}

