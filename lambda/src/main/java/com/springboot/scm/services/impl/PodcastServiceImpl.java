
package com.springboot.scm.services.impl;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.Podcast;
import com.springboot.scm.repositories.PodcastRepo;
import com.springboot.scm.services.PodcastService;
import com.springboot.scm.employeeEntities.EmployeeDetails;

@Service
public class PodcastServiceImpl implements PodcastService {

    @Autowired
    private PodcastRepo podcastRepo;

    // =========================================================
    // SAVE PODCAST
    // =========================================================

    @Override
    public Podcast savePodcast(Podcast podcast) {
        return podcastRepo.save(podcast);
    }

    // =========================================================
    // UPDATE PODCAST
    // =========================================================

    @Override
    public Podcast updatePodcast(Podcast podcast) { 
        return podcastRepo.save(podcast);
    }

    // =========================================================
    // AUTOMATIC SCHEDULE STATUS CHECK
    // No database update required because schedule status
    // is calculated using Podcast.getScheduleStatus().
    // =========================================================

    @Override
    @Scheduled(
        cron = "0 0 0 * * *",
        zone = "Asia/Kolkata"
    )
    public void updatePodcastStatuses() {

        List<Podcast> podcasts = podcastRepo.findAll();

        for (Podcast podcast : podcasts) {

            System.out.println(
                "Podcast ID: " + podcast.getId()
                + " | Date: " + podcast.getDate()
                + " | Schedule: " + podcast.getScheduleStatus()
                + " | Enabled: " + podcast.isEnabled()
            );
        }
    }

    // =========================================================
    // GET ALL PODCASTS WITH PAGINATION
    // =========================================================

    @Override
    public Page<Podcast> getAllPodcast(
            int size,
            int page,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return podcastRepo.findAll(pageable);
    }

    // =========================================================
    // DELETE PODCAST
    // =========================================================

    @Override
    public void deletePodcast(long id) {
        podcastRepo.deleteById(id);
    }

    // =========================================================
    // GET PODCAST BY ID
    // =========================================================

    @Override
    public Optional<Podcast> getById(Long id) {
        return podcastRepo.findById(id);
    }

    // =========================================================
    // SEARCH PODCASTS
    // =========================================================

    @Override
    public Page<Podcast> searchByFieldsName(
            String hostName,
            String guestName,
            Date date,
            String status,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return podcastRepo.searchPodcasts(
                hostName,
                guestName,
                date == null ? null : date.toLocalDate(),
                status,
                pageable
        );
    }

    // =========================================================
    // EMPLOYEE OPERATIONS
    // =========================================================

    // Get podcasts assigned to employee

    @Override
    public List<Podcast> getMyPodcasts(String employeeId) {

        return podcastRepo
                .findByAssignedEmployee_EmployeeIdOrderByCreatedAtDesc(
                        employeeId);
    }

    // Get one podcast assigned to employee

    @Override
    public Podcast getMyPodcast(Long id, String employeeId) {

        return podcastRepo
                .findByIdAndAssignedEmployee_EmployeeId(id, employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Podcast not found."));
    }

    // Count employee podcasts

    @Override
    public long countMyPodcasts(String employeeId) {

        return podcastRepo
                .countByAssignedEmployee_EmployeeId(employeeId);
    }

    // Count pending employee podcasts

    @Override
    public long countMyPendingPodcasts(String employeeId) {

        return podcastRepo
                .countByAssignedEmployee_EmployeeIdAndStatusIgnoreCase(
                        employeeId, "SUBMITTED");
    }

    // Count published employee podcasts

    @Override
    public long countMyPublishedPodcasts(String employeeId) {

        return podcastRepo
                .countByAssignedEmployee_EmployeeIdAndStatusIgnoreCase(
                        employeeId, "PUBLISHED");
    }

    // =========================================================
    // EMPLOYEE UPDATE PODCAST
    // =========================================================

    @Override
    @Transactional
    public Podcast updateMyPodcast(
            Long id,
            String employeeId,
            Podcast form) {

        Podcast existing = getMyPodcast(id, employeeId);

        if (!List.of("ASSIGNED", "IN_PROGRESS", "REJECTED")
                .contains(existing.getStatus())) {

            throw new IllegalStateException(
                    "This podcast cannot be edited in its current status.");
        }

        existing.setTitle(form.getTitle());
        existing.setTopic(form.getTopic());
        existing.setGuestName(form.getGuestName());
        existing.setDescription(form.getDescription());
        existing.setCategory(form.getCategory());

        // Correct LocalDate getter
        existing.setDate(form.getDate());

        existing.setTime(form.getTime());
        existing.setDuration(form.getDuration());
        existing.setPodcastUrl(form.getPodcastUrl());
        existing.setThumbnailUrl(form.getThumbnailUrl());
        existing.setRemark(form.getRemark());

        existing.setStatus("IN_PROGRESS");

        return podcastRepo.save(existing);
    }

    // =========================================================
    // EMPLOYEE SUBMIT PODCAST
    // =========================================================

    @Override
    @Transactional
    public void submitPodcast(Long id, String employeeId) {

        Podcast podcast = getMyPodcast(id, employeeId);

        if (!List.of("ASSIGNED", "IN_PROGRESS", "REJECTED")
                .contains(podcast.getStatus())) {

            throw new IllegalStateException(
                    "This podcast cannot be submitted.");
        }

        if (podcast.getTitle() == null
                || podcast.getTitle().isBlank()) {

            throw new IllegalArgumentException(
                    "Podcast title is required.");
        }

        if (podcast.getPodcastUrl() == null
                || podcast.getPodcastUrl().isBlank()) {

            throw new IllegalArgumentException(
                    "Please provide the podcast recording URL.");
        }

        podcast.setStatus("SUBMITTED");
        podcast.setSubmittedAt(LocalDateTime.now());

        podcastRepo.save(podcast);
    }

    // =========================================================
    // MANAGER OPERATIONS
    // =========================================================

    // Get manager assigned podcasts

    @Override
    public List<Podcast> getManagerPodcasts(String managerId) {

        return podcastRepo
                .findByAssignedBy_EmployeeIdOrderByCreatedAtDesc(
                        managerId);
    }

    // Get manager specific podcast

    @Override
    public Podcast getManagerPodcast(Long id, String managerId) {

        return podcastRepo
                .findByIdAndAssignedBy_EmployeeId(id, managerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Podcast not found."));
    }

    // Count manager podcasts

    @Override
    public long countManagerPodcasts(String managerId) {

        return podcastRepo
                .countByAssignedBy_EmployeeId(managerId);
    }

    // Count manager pending review

    @Override
    public long countManagerPendingReview(String managerId) {

        return podcastRepo
                .countByAssignedBy_EmployeeIdAndStatusIgnoreCase(
                        managerId, "SUBMITTED");
    }

    // Count manager published podcasts

    @Override
    public long countManagerPublished(String managerId) {

        return podcastRepo
                .countByAssignedBy_EmployeeIdAndStatusIgnoreCase(
                        managerId, "PUBLISHED");
    }

    // =========================================================
    // MANAGER ASSIGN PODCAST TO ANY EMPLOYEE
    // =========================================================

    @Override
    @Transactional
    public Podcast assignPodcast(
            EmployeeDetails manager,
            EmployeeDetails assignedEmployee,
            Podcast podcast) {

        podcast.setId(null);

        podcast.setAssignedBy(manager);
        podcast.setAssignedEmployee(assignedEmployee);

        // Initial workflow status
        podcast.setStatus("ASSIGNED");

        // Activate podcast
        podcast.setEnabled(true);

        // Recording information will be added by assigned employee
        podcast.setPodcastUrl(null);
        podcast.setThumbnailUrl(null);

        // Reset review information
        podcast.setReviewedBy(null);
        podcast.setReviewedAt(null);
        podcast.setSubmittedAt(null);
        podcast.setPublishedAt(null);

        return podcastRepo.save(podcast);
    }

    // =========================================================
    // MANAGER APPROVE PODCAST
    // =========================================================

    @Override
    @Transactional
    public void approvePodcast(Long id, EmployeeDetails manager) {

        Podcast podcast = getManagerPodcast(
                id, manager.getEmployeeId());

        if (!"SUBMITTED".equalsIgnoreCase(podcast.getStatus())) {

            throw new IllegalStateException(
                    "Only submitted podcasts can be approved.");
        }

        podcast.setStatus("APPROVED");
        podcast.setReviewedBy(manager.getName());
        podcast.setReviewedAt(LocalDateTime.now());

        podcastRepo.save(podcast);
    }

    // =========================================================
    // MANAGER REJECT PODCAST
    // =========================================================

    @Override
    @Transactional
    public void rejectPodcast(
            Long id,
            EmployeeDetails manager,
            String remarks) {

        Podcast podcast = getManagerPodcast(
                id, manager.getEmployeeId());

        if (!"SUBMITTED".equalsIgnoreCase(podcast.getStatus())) {

            throw new IllegalStateException(
                    "Only submitted podcasts can be rejected.");
        }

        podcast.setStatus("REJECTED");
        podcast.setReviewedBy(manager.getName());
        podcast.setReviewedAt(LocalDateTime.now());
        podcast.setRemark(remarks);

        podcastRepo.save(podcast);
    }

    // =========================================================
    // MANAGER PUBLISH PODCAST
    // =========================================================

    @Override
    @Transactional
    public void publishPodcast(Long id, EmployeeDetails manager) {

        Podcast podcast = getManagerPodcast(
                id, manager.getEmployeeId());

        if (!"APPROVED".equalsIgnoreCase(podcast.getStatus())) {

            throw new IllegalStateException(
                    "Only approved podcasts can be published.");
        }

        podcast.setStatus("PUBLISHED");
        podcast.setPublishedAt(LocalDateTime.now());

        podcastRepo.save(podcast);
    }
}
