package com.springboot.scm.entities;

import java.time.LocalDate;
import java.time.LocalTime;

import com.springboot.scm.employeeEntities.EmployeeDetails;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "anchor_show_schedules")
@Getter @Setter
public class AnchorShowSchedule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String showTitle;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private LocalDate showDate;

    @Column(nullable = false)
    private LocalTime showTime;

    private LocalTime endTime;

    @Column(length = 100)
    private String studio;

    @Column(length = 30)
    private String status = "SCHEDULED"; // SCHEDULED, COMPLETED, CANCELLED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "anchor_employee_id", nullable = false)
    private EmployeeDetails anchor;
}
