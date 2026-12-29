package com.springboot.scm.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.enums.InterviewMode;
import com.springboot.scm.enums.InterviewResult;
import com.springboot.scm.enums.InterviewStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "interviews")
@Getter
@Setter
@NoArgsConstructor
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Candidate name is required.")
    @Column(nullable = false)
    private String candidateName;

    @NotBlank(message = "Candidate email is required.")
    @Email(message = "Please enter a valid email address.")
    @Column(nullable = false)
    private String candidateEmail;

   

    @NotBlank(message = "Candidate phone is required.")
    private String candidatePhone;

    // Related job opening
    @NotNull(message = "Please select a job opening.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opening_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Opening opening;

    // Interview details
    @Column(nullable = false)
    private String interviewRound;

    @Column(nullable = false)
    @NotNull(message = "date is required.")
    private LocalDate interviewDate;

    @Column(nullable = false)
    @NotNull(message = "Time is required.")
    private LocalTime interviewTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InterviewMode interviewMode;

    // Assigned interviewer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interviewer_employee_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EmployeeDetails interviewer;

    private String meetingLink;

    private String interviewLocation;

    // Interview progress
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InterviewStatus status = InterviewStatus.SCHEDULED;

    // Interview decision
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InterviewResult result = InterviewResult.PENDING;

    @Column(length = 5000)
    private String feedback;

   
    private LocalDateTime createdAt;

   
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();

        if (this.status == null) {
            this.status = InterviewStatus.SCHEDULED;
        }

        if (this.result == null) {
            this.result = InterviewResult.PENDING;
        }
    }

    @jakarta.persistence.PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}