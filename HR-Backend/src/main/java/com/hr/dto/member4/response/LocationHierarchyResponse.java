package com.hr.dto.member4.response;

import java.math.BigDecimal;

public record LocationHierarchyResponse(
        BigDecimal locationId,
        String city
) {}