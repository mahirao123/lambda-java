
package com.springboot.scm.entities;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import com.springboot.scm.employeeEntities.EmployeeDetails;

@Entity
@Table(name = "podcasts")
@Getter
@Setter
public class Podcast {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Episode information
    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 300)
    private String topic;

    @Column(length = 200)
    private String guestName;

    @Column(length = 1000)
    private String description;

    @Column(length = 100)
    private String category;

    // Recording schedule
    private LocalDate date;

    private LocalTime time;

    @Column(length = 50)
    private String duration;

    // Media information
    @Column(length = 2000)
    private String podcastUrl;

    @Column(length = 1000)
    private String thumbnailUrl;

    @Column(length = 2000)
    private String remark;

    // Podcast workflow status
    @Column(nullable = false, length = 30)
    private String status = "ASSIGNED";

    // Activation status
    @Column(nullable = false)
    private boolean enabled = true;

    // Employee assigned to host the podcast
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_employee_id", nullable = false)
    private EmployeeDetails assignedEmployee;

    // Manager who assigned the podcast
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_employee_id", nullable = false)
    private EmployeeDetails assignedBy;

    // Manager/editor who reviewed it
    @Column(length = 255)
    private String reviewedBy;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private LocalDateTime publishedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Calculated schedule status (not stored in database)
    @Transient
    public String getScheduleStatus() {

        if (date == null) {
            return "UNSCHEDULED";
        }

        LocalDate today = LocalDate.now();

        if (date.isBefore(today)) {
            return "ENDED";
        }

        if (date.isAfter(today)) {
            return "UPCOMING";
        }

        return "TODAY";
    }
}
