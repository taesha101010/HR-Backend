package com.hr.repository;

import com.hr.entity.Region;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RegionRepositoryTest {

    @Autowired
    private RegionRepository regionRepository;

    @Test
    void shouldRetrieveExistingRegions() {

        List<Region> regions = regionRepository.findAll();

        System.out.println("Total regions: " + regions.size());

        regions.forEach(region ->
                System.out.println(
                        "ID: " + region.getRegionId()
                                + " | Name: " + region.getRegionName()
                )
        );

        assertNotNull(regions);
        assertTrue(regions.size() >= 5);
    }
}
