package com.hr.controller.rest;
import com.hr.dto.member4.response.RegionResponse;
import com.hr.dto.member4.response.RegionEmployeeResponse;


import com.hr.service.member4.RegionService;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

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


}