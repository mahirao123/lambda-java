package com.springboot.scm.services;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.entities.Podcast;

public interface PodcastService {
	
	Podcast savePodcast(Podcast podcast);
	
	Page<Podcast>getAllPodcast(int size, int page, String sortBy, String direction);
	
	Podcast updatePodcast(Podcast podcast);
	
	void deletePodcast(long id);
	
	Optional<Podcast> getById(Long id);
	
	Page<Podcast>searchByFieldsName(String hostName,String guestName, Date date,String status,int page,int size,String sortBy,String direction);

	public void updatePodcastStatuses();
	
	 // Employee operations
    List<Podcast> getMyPodcasts(String employeeId);

    Podcast getMyPodcast(Long id, String employeeId);

    long countMyPodcasts(String employeeId);

    long countMyPendingPodcasts(String employeeId);

    long countMyPublishedPodcasts(String employeeId);

    Podcast updateMyPodcast(
            Long id,
            String employeeId,
            Podcast form);

    void submitPodcast(Long id, String employeeId);

    // Manager operations
    List<Podcast> getManagerPodcasts(String managerId);

    Podcast getManagerPodcast(Long id, String managerId);

    long countManagerPodcasts(String managerId);

    long countManagerPendingReview(String managerId);

    long countManagerPublished(String managerId);

    Podcast assignPodcast(
            EmployeeDetails manager,
            EmployeeDetails assignedEmployee,
            Podcast podcast);

    void approvePodcast(
            Long id,
            EmployeeDetails manager);

    void rejectPodcast(
            Long id,
            EmployeeDetails manager,
            String remarks);

    void publishPodcast(
            Long id,
            EmployeeDetails manager);
}
