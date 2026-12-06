package com.hr.dto.member4.response;

import java.util.List;

public record CountryHierarchyResponse(
        String countryId,
        String countryName,
        List<LocationHierarchyResponse> locations
) {}