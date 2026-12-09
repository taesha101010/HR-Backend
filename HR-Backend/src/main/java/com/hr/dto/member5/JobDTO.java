package com.hr.dto.member5;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// DTO used to transfer job details between the backend and frontend.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobDTO {

    // Unique ID of the job.
    @NotBlank(message = "Job ID is required.")
    @Size(max = 10, message = "Job ID cannot exceed 10 characters.")
    @Pattern(
            regexp = "^[A-Z][A-Z0-9_]{0,9}$",
            message = "Enter a valid Job ID using uppercase letters, numbers and underscores."
    )
    private String jobId;

    // Name or title of the job.
    @NotBlank(message = "Job title is required.")
    @Size(min = 3, max = 35,
            message = "Job title must contain 3 to 35 characters.")
    @Pattern(
            regexp = "^[A-Za-z][A-Za-z0-9 /-]{2,34}$",
            message = "Please enter a valid job title."
    )
    private String jobTitle;

    // Minimum salary allowed for this job.
    @NotNull(message = "Minimum salary is required.")
    @DecimalMin(value = "0", message = "Minimum salary cannot be negative.")
    @DecimalMax(value = "999999", message = "Minimum salary cannot exceed 999999.")
    @Digits(integer = 6, fraction = 0,
            message = "Minimum salary must be a whole number.")
    private BigDecimal minSalary;

    // Maximum salary allowed for this job.
    @NotNull(message = "Maximum salary is required.")
    @DecimalMin(value = "0", message = "Maximum salary cannot be negative.")
    @DecimalMax(value = "999999", message = "Maximum salary cannot exceed 999999.")
    @Digits(integer = 6, fraction = 0,
            message = "Maximum salary must be a whole number.")
    private BigDecimal maxSalary;
}