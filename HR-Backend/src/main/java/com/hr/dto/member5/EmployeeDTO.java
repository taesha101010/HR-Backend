package com.hr.dto.member5;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

// DTO used to transfer employee details between the backend and frontend.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {
    // Unique ID of the employee.
    private BigDecimal employeeId;

    // Basic personal details of the employee.
    private String firstName;
    private String lastName;

    // Employee contact information.
    private String email;
    private String phoneNumber;

    // Date when the employee joined the organization.
    private LocalDate hireDate;

    // Employee salary and commission percentage.
    private BigDecimal salary;
    private BigDecimal commissionPct;

    // Related job information.
    private String jobId;
    private String jobTitle;

    // Related department information.
    private BigDecimal departmentId;
    private String departmentName;
}