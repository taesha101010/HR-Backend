package com.hr.controller.rest;

import com.hr.entity.Region;
import com.hr.repository.RegionRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/regions")
public class RegionRestController {

    private final RegionRepository regionRepository;

    public RegionRestController(RegionRepository regionRepository) {
        this.regionRepository = regionRepository;
    }

    @GetMapping
    public List<RegionResponse> getAllRegions() {
        return regionRepository.findAll()
                .stream()
                .map(region -> new RegionResponse(
                        region.getRegionId(),
                        region.getRegionName()
                ))
                .toList();
    }

    public record RegionResponse(
            BigDecimal regionId,
            String regionName
    ) {}
}
