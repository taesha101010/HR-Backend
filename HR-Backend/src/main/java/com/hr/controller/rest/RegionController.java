package com.hr.controller.rest;
import com.hr.dto.member4.response.RegionResponse;
import com.hr.dto.member4.response.RegionEmployeeResponse;
import com.hr.service.member4.RegionService;
import com.hr.dto.member4.response.RegionHierarchyResponse;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

import com.hr.dto.member4.request.RegionRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import com.hr.dto.member4.request.RegionUpdateRequest;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/regions")
public class RegionController {

    private final RegionService regionService;

    public RegionController(RegionService regionService) {
        this.regionService = regionService;
    }

    @GetMapping
    public List<RegionResponse> getAllRegions() {
        return regionService.getAllRegions();
    }

    @GetMapping("/{id}")
    public RegionResponse getRegionById(@PathVariable BigDecimal id) {
        return regionService.getRegionById(id);
    }

    // Get all employees working in a particular region
    @GetMapping("/{id}/employees_details")
    public List<RegionEmployeeResponse> getEmployeesByRegion(
            @PathVariable BigDecimal id) {

        return regionService.getEmployeesByRegion(id);
    }

    // Get complete region hierarchy
    @GetMapping("/{id}/hierarchy")
    public RegionHierarchyResponse getRegionHierarchy(
            @PathVariable BigDecimal id) {

        return regionService.getRegionHierarchy(id);
    }

    // Create a new region
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegionResponse createRegion(
            @Valid @RequestBody RegionRequest request) {

        return regionService.createRegion(request);
    }

    @PutMapping("/{id}")
    public RegionResponse updateRegion(
            @PathVariable BigDecimal id,
            @Valid @RequestBody RegionUpdateRequest request) {

        return regionService.updateRegion(id, request);
    }

}