package com.springboot.scm.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.entities.SocialMediaUrls;

@Repository
public interface SocialMediaUrlsRepo extends JpaRepository<SocialMediaUrls,String> {
	
 //	custom finder method
	Page <EmployeeDetails> findByEmployee(EmployeeDetails employee ,Pageable pageable);
	
 //custom query method to get all contacts of a user
	@Query("SELECT s from SocialMediaUrls s WHERE s.employee.id= :employeeId")
	List <SocialMediaUrls> findByEmployeeId(@Param("employeeId") String employeeId);
	
 //	custom finder method	

	@Query("""
				SELECT s FROM SocialMediaUrls s WHERE s.employee = :employee AND (
				    LOWER(s.address) LIKE LOWER(CONCAT('%', :keyword, '%'))
				    OR LOWER(s.subject) LIKE LOWER(CONCAT('%', :keyword, '%'))
				)
			""")
	Page<SocialMediaUrls> findByEmployee(@Param("employee") EmployeeDetails employee, @Param("keyword") String keyword,Pageable pageable);
		Page<SocialMediaUrls> findBySubjectContainingIgnoreCaseOrAddressContainingIgnoreCaseOrderByDateTimeDesc
	                                            (String subject,String address,Pageable pageable);
	
	
	Page<SocialMediaUrls> findByEmployeeAndSubjectContainingIgnoreCaseOrAddressContainingIgnoreCaseOrderByDateTimeDesc 
	                                            (EmployeeDetails employee ,String subject,String address,Pageable pageable);
	
	List<SocialMediaUrls> findTop10ByIdOrderByDateTimeDesc(String id);

	Page<SocialMediaUrls>findByDateTimeBeforeOrderByDateTimeDesc(LocalDateTime dateTime,Pageable pageable);
	
    // Today's social media posts
    long countByDateTimeBetween(
        LocalDateTime start,
        LocalDateTime end
    );

    // Recent social media posts
    List<SocialMediaUrls> findTop5ByOrderByDateTimeDesc();

    // Posts uploaded by an employee
long countByEmployee_EmployeeId(String employeeId);

long countByYoutubeSortLinkIsNotNullAndYoutubeSortLinkNot(String value);

long countByOtherLinkIsNotNullAndOtherLinkNot(String value);

long countByYoutubeLinkIsNotNullAndYoutubeLinkNot(String value);

long countByInstagramSortLinkIsNotNullAndInstagramSortLinkNot(String value);

long countByFacebookSortLinkIsNotNullAndFacebookSortLinkNot(String value);

long countByEmergencyVideoIsNotNullAndEmergencyVideoNot(String value);


//=====================================================
//REPORTER-WISE MEDIA COUNTS
//=====================================================

//1. YOUTUBE CONTENT
long countByEmployee_EmployeeIdAndYoutubeLinkIsNotNullAndYoutubeLinkNot(
     String employeeId, String value);


//2. YOUTUBE SORT CONTENT
long countByEmployee_EmployeeIdAndYoutubeSortLinkIsNotNullAndYoutubeSortLinkNot(
     String employeeId, String value);


//3. OTHER MEDIA CONTENT
long countByEmployee_EmployeeIdAndOtherLinkIsNotNullAndOtherLinkNot(
     String employeeId, String value);


//4. INSTAGRAM SORT CONTENT
long countByEmployee_EmployeeIdAndInstagramSortLinkIsNotNullAndInstagramSortLinkNot(
     String employeeId, String value);


//5. FACEBOOK SORT CONTENT
long countByEmployee_EmployeeIdAndFacebookSortLinkIsNotNullAndFacebookSortLinkNot(
     String employeeId, String value);


//6. EMERGENCY VIDEO
long countByEmployee_EmployeeIdAndEmergencyVideoIsNotNullAndEmergencyVideoNot(
     String employeeId, String value);
 
// =========================================
// EMPLOYEE-SPECIFIC POSTS
// =========================================

Page<SocialMediaUrls> findByEmployee_EmployeeId(
        String employeeId, Pageable pageable);

List<SocialMediaUrls> findByEmployee_EmployeeIdOrderByDateTimeDesc(
        String employeeId);

List<SocialMediaUrls> findTop10ByEmployee_EmployeeIdOrderByDateTimeDesc(
        String employeeId);


// Get one post belonging to a specific employee
Optional<SocialMediaUrls> findByIdAndEmployee_EmployeeId(
        String id, String employeeId);

// =========================================
// EMPLOYEE SEARCH
// =========================================

@Query("""
    SELECT s FROM SocialMediaUrls s
    WHERE s.employee.employeeId = :employeeId
    AND (
        LOWER(COALESCE(s.address, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(COALESCE(s.subject, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(COALESCE(s.mediaType, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
    ORDER BY s.dateTime DESC
    """)
Page<SocialMediaUrls> searchEmployeePosts(
        @Param("employeeId") String employeeId,
        @Param("keyword") String keyword,
        Pageable pageable);

// =========================================
// EDITOR - ALL EMPLOYEE POSTS
// =========================================

Page<SocialMediaUrls> findAllByOrderByDateTimeDesc(
        Pageable pageable);



// Search all employee posts
@Query("""
    SELECT s FROM SocialMediaUrls s
    WHERE
        LOWER(COALESCE(s.subject, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(COALESCE(s.address, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(COALESCE(s.postedBy, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
    ORDER BY s.dateTime DESC
    """)
Page<SocialMediaUrls> searchAllPosts(
        @Param("keyword") String keyword,
        Pageable pageable);


}
