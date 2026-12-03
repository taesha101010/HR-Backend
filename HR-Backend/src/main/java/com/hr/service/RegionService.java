package com.hr.service;

import com.hr.dto.member4.response.RegionResponse;
import com.hr.entity.Region;
import com.hr.repository.RegionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RegionService {

    private final RegionRepository regionRepository;

    public RegionService(RegionRepository regionRepository) {
        this.regionRepository = regionRepository;
    }

    // Get all regions
    public List<RegionResponse> getAllRegions() {

        return regionRepository.findAll()
                .stream()
                .map(region -> new RegionResponse(
                        region.getRegionId(),
                        region.getRegionName()
                ))
                .toList();
    }

    // Get region by ID
    public RegionResponse getRegionById(BigDecimal id) {

        Region region = regionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Region not found with ID: " + id
                ));

        return new RegionResponse(
                region.getRegionId(),
                region.getRegionName()
        );
    }
}