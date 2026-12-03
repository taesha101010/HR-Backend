package com.hr.dto.member4.response;

import java.math.BigDecimal;

public record RegionResponse(
        BigDecimal regionId,
        String regionName
) {
}