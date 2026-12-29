package com.springboot.scm.entities;

import java.time.LocalDateTime;

import com.springboot.scm.employeeEntities.EmployeeDetails;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "anchor_recordings")
@Getter @Setter
public class AnchorRecording {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String videoUrl;

    @Column(length = 255)
    private String cloudinaryId;

    @Column(length = 30)
    private String status = "SUBMITTED"; // DRAFT, SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED

    @Column(length = 2000)
    private String remarks;

    private LocalDateTime recordedAt = LocalDateTime.now();
    private LocalDateTime submittedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "anchor_employee_id", nullable = false)
    private EmployeeDetails anchor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id")
    private AnchorAssignment assignment;
}
