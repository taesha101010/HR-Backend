package com.hr.dto.member5;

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
    private String jobId;

    // Name or title of the job.
    private String jobTitle;

    // Minimum salary allowed for this job.
    private BigDecimal minSalary;

    // Maximum salary allowed for this job.
    private BigDecimal maxSalary;
}