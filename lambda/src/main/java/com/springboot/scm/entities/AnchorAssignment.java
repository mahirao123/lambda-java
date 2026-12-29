package com.springboot.scm.entities;

import java.time.LocalDateTime;

import com.springboot.scm.employeeEntities.EmployeeDetails;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "anchor_assignments")
@Getter @Setter
public class AnchorAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Lob @Column(columnDefinition = "LONGTEXT")
    private String scriptContent;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, length = 30)
    private String status = "ASSIGNED"; // ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED

    private LocalDateTime deadline;
    private LocalDateTime assignedAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "anchor_employee_id", nullable = false)
    private EmployeeDetails anchor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_employee_id")
    private EmployeeDetails assignedBy;
}
