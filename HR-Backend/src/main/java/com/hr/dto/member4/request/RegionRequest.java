
package com.hr.dto.member4.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RegionRequest(

        @NotNull(message = "Region ID is required")
        BigDecimal regionId,

        @NotBlank(message = "Region name is required")
        @Size(max = 25, message = "Region name cannot exceed 25 characters")
        String regionName

) {}
