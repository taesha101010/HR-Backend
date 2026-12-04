package com.hr.dto.member4.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegionEmployeeResponse(
        BigDecimal employeeId,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        LocalDate hireDate,
        BigDecimal salary,
        String jobTitle,
        BigDecimal departmentId,
        String departmentName,
        BigDecimal locationId,
        String city,
        String countryName
) {}