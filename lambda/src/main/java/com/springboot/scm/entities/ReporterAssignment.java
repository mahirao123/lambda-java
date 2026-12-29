
package com.springboot.scm.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.springboot.scm.employeeEntities.EmployeeDetails;

import jakarta.persistence.*;
import lombok.Data;


@Entity
@Table(name = "reporter_assignments")
@Data
public class ReporterAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String assignmentType;

    @Column(length = 200)
    private String location;

    @Column(nullable = false)
    private LocalDate deadline;

    @Column(length = 30)
    private String priority = "MEDIUM";

    @Column(nullable = false, length = 30)
    private String status = "ASSIGNED";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_employee_id", nullable = false)
    private EmployeeDetails reporter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_employee_id", nullable = false)
    private EmployeeDetails assignedBy;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Column(columnDefinition = "TEXT")
    private String submittedContent;

    @Column(length = 1000)
    private String submissionUrl;

    @Column(columnDefinition = "TEXT")
    private String managerRemarks;

    private LocalDateTime submittedAt;

    private LocalDateTime reviewedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
