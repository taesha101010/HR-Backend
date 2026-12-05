package com.hr.dto.member1.response;

import java.util.List;

public record DepartmentPageResponse(

        List<DepartmentResponse> content,

        int currentPage,

        int totalPages,

        long totalElements,

        int pageSize,

        boolean first,

        boolean last

) {
}
