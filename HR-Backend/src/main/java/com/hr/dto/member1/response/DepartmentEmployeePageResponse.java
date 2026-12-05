package com.hr.dto.member1.response;

import java.util.List;

public record DepartmentEmployeePageResponse(

        List<DepartmentEmployeeResponse> content,

        int currentPage,

        int totalPages,

        long totalElements,

        int pageSize,

        boolean first,

        boolean last

) {
}
