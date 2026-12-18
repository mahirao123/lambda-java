package com.springboot.scm.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.entities.SocialMediaUrls;
import org.springframework.data.domain.Pageable;

public interface SocialMediaUrlsService {
	
	SocialMediaUrls saveSocialMediaUrlsLink(SocialMediaUrls url);
	
	SocialMediaUrls updateSocialMediaUrlsLink(SocialMediaUrls url);
	
	Page<SocialMediaUrls>getAll(int size, int page, String sortBy, String direction);
	
	Page<SocialMediaUrls>getAllByEmployee(EmployeeDetails employee,int page,int size,String sortBy,String direction);
	
	void deletSocilaMediaUrlsLink(String id);
	
	Optional<SocialMediaUrls> getById(String id);
	
	Page<SocialMediaUrls>searchBySubjectOrAddress(String subjectKeyword,String addressKeyword,int page,int size,String sortBy,String direction);	
	
	Page<SocialMediaUrls>searchByEmployeeAndSubjectOrAddress(EmployeeDetails employee,String Keyword,int page,int size,String sortBy,String direction);
	
    Page<SocialMediaUrls>searchByDateTime(LocalDateTime dateTime,int page,int size,String sortBy,String direction);
    
    long getEmployeePostCount(String employeeId);
    
  SocialMediaUrls getByIdAndEmployee(
  String id, String employeeId);

List<SocialMediaUrls> getPostsByEmployee(
  String employeeId);

Page<SocialMediaUrls> getPostsByEmployee(
  String employeeId, Pageable pageable);

Page<SocialMediaUrls> searchEmployeePosts(
  String employeeId, String keyword, Pageable pageable);

Page<SocialMediaUrls> getAllPosts(Pageable pageable);


}



//package com.springboot.scm.services;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//
//import com.springboot.scm.entities.SocialMediaUrls;
//
//public interface SocialMediaUrlsService {
//
//  SocialMediaUrls save(SocialMediaUrls socialMediaUrls);
//
//  SocialMediaUrls getById(String id);
//
//  SocialMediaUrls getByIdAndEmployee(
//          String id, String employeeId);
//
//  List<SocialMediaUrls> getPostsByEmployee(
//          String employeeId);
//
//  Page<SocialMediaUrls> getPostsByEmployee(
//          String employeeId, Pageable pageable);
//
//  Page<SocialMediaUrls> searchEmployeePosts(
//          String employeeId, String keyword, Pageable pageable);
//
//  Page<SocialMediaUrls> getAllPosts(Pageable pageable);
//
//  void delete(String id);
//
// 
//}

