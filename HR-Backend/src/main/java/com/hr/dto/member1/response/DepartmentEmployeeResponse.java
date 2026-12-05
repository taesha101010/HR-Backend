package com.hr.dto.member1.response;

import java.math.BigDecimal;

public record DepartmentEmployeeResponse(

        String employeeName,

        String email,

        String jobTitle,

        BigDecimal salary

) {
}
