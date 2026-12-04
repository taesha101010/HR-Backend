package com.hr.dto.member3;

import java.math.BigDecimal;

public record EmployeeManagerResponse(
        String employeeName,
        BigDecimal managerId,
        String department
) {
}