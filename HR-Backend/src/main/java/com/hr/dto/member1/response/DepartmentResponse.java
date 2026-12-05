package com.hr.dto.member1.response;

import java.math.BigDecimal;

public record DepartmentResponse(

        BigDecimal departmentId,

        String departmentName,

        String managerName,

        String locationName

) {
}
