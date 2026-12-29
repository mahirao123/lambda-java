
package com.springboot.scm.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.springboot.scm.enums.OpeningStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Column;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Opening {

    @Id
    private String id;

    private String role;

    private String department;

    private String link;

    private Integer vacancies;

    private String location;

    private Integer minExperienceYears;

    private Integer maxExperienceYears;

    private BigDecimal minSalary;

    private BigDecimal maxSalary;

    private LocalDate startDate;

    private LocalDate endDate;

    @Column(length = 5000)
    private String about;

    @Enumerated(EnumType.STRING)
    private OpeningStatus status = OpeningStatus.OPEN;
}
