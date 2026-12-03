package com.hr.dto.member2;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(BigDecimal employeeId, String firstName, String lastName,
                               String fullName, String email, String phoneNumber,
                               LocalDate hireDate, String jobId, String jobTitle,
                               BigDecimal salary, BigDecimal commissionPct,
                               BigDecimal managerId, String managerName,
                               BigDecimal departmentId, String departmentName) {}
