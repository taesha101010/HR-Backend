package com.hr.dto.member4.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegionUpdateRequest(

        @NotBlank(message = "Region name is required")
        @Size(max = 25, message = "Region name cannot exceed 25 characters")
        String regionName

) {}