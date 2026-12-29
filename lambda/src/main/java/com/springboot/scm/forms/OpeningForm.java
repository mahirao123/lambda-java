
package com.springboot.scm.forms;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OpeningForm {

    @NotBlank(message = "Role is required")
    private String role;

    private String department;

    @NotBlank(message = "Registration link is required")
    private String link;

    @Min(value = 1, message = "At least one vacancy is required")
    private Integer vacancies;

    private String location;

    @Min(value = 0, message = "Experience cannot be negative")
    private Integer minExperienceYears;

    @Min(value = 0, message = "Experience cannot be negative")
    private Integer maxExperienceYears;

    @DecimalMin(value = "0.0", message = "Salary cannot be negative")
    private BigDecimal minSalary;

    @DecimalMin(value = "0.0", message = "Salary cannot be negative")
    private BigDecimal maxSalary;

    @NotNull(message = "Start date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private String about;
}
