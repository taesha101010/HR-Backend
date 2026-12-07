
package com.hr.service.member4;

import com.hr.dto.member4.request.RegionUpdateRequest;
import com.hr.dto.member4.response.RegionResponse;
import com.hr.dto.member4.response.RegionEmployeeResponse;
import com.hr.dto.member4.response.RegionHierarchyResponse;
import com.hr.dto.member4.response.CountryHierarchyResponse;
import com.hr.dto.member4.response.LocationHierarchyResponse;

import com.hr.entity.Region;
import com.hr.entity.Employee;
import com.hr.entity.Country;
import com.hr.entity.Location;
import com.hr.entity.Department;

import com.hr.repository.RegionRepository;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.CountryRepository;
import com.hr.repository.LocationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedHashMap;

import com.hr.dto.member4.request.RegionRequest;


@Service
public class RegionService {

    private final RegionRepository regionRepository;
    private final EmployeeRepository employeeRepository;
    private final CountryRepository countryRepository;
    private final LocationRepository locationRepository;

    public RegionService(
            RegionRepository regionRepository,
            EmployeeRepository employeeRepository,
            CountryRepository countryRepository,
            LocationRepository locationRepository) {

        this.regionRepository = regionRepository;
        this.employeeRepository = employeeRepository;
        this.countryRepository = countryRepository;
        this.locationRepository = locationRepository;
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

    // Get complete region hierarchy
    @Transactional(readOnly = true)
    public RegionHierarchyResponse getRegionHierarchy(BigDecimal regionId) {

        Region region = regionRepository.findById(regionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Region not found with ID: " + regionId
                ));

        // Fetch all countries belonging to the region
        List<Country> countries =
                countryRepository.findByRegion_RegionId(regionId);

        // Fetch all locations belonging to the region
        List<Location> locations =
                locationRepository.findByCountry_Region_RegionId(regionId);

        // Group locations by country ID
        Map<String, List<LocationHierarchyResponse>> locationsByCountry =
                new LinkedHashMap<>();

        for (Location location : locations) {

            String countryId = location.getCountry().getCountryId();

            LocationHierarchyResponse locationResponse =
                    new LocationHierarchyResponse(
                            location.getLocationId(),
                            location.getCity()
                    );

            locationsByCountry
                    .computeIfAbsent(countryId, key -> new ArrayList<>())
                    .add(locationResponse);
        }

        // Build country hierarchy
        List<CountryHierarchyResponse> countryResponses =
                countries.stream()
                        .map(country -> new CountryHierarchyResponse(
                                country.getCountryId(),
                                country.getCountryName(),
                                locationsByCountry.getOrDefault(
                                        country.getCountryId(),
                                        List.of()
                                )
                        ))
                        .toList();

        // Return complete hierarchy with summary counts
        return new RegionHierarchyResponse(
                region.getRegionId(),
                region.getRegionName(),
                countries.size(),
                locations.size(),
                countryResponses
        );
    }

    // Get all employees working in a region
    @Transactional(readOnly = true)
    public List<RegionEmployeeResponse> getEmployeesByRegion(
            BigDecimal regionId) {

        // Check whether region exists
        if (!regionRepository.existsById(regionId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Region not found with ID: " + regionId
            );
        }

        // Fetch employees directly using the derived query method
        List<Employee> employees =
                employeeRepository
                        .findByDepartment_Location_Country_Region_RegionId(
                                regionId
                        );

        // Convert Employee entities into response DTOs
        return employees.stream()
                .map(employee -> {

                    Department department = employee.getDepartment();
                    Location location = department.getLocation();

                    return new RegionEmployeeResponse(
                            employee.getEmployeeId(),
                            employee.getFirstName(),
                            employee.getLastName(),
                            employee.getEmail(),
                            employee.getPhoneNumber(),
                            employee.getHireDate(),
                            employee.getSalary(),
                            employee.getJob() != null
                                    ? employee.getJob().getJobTitle() : null,
                            department.getDepartmentId(),
                            department.getDepartmentName(),
                            location.getLocationId(),
                            location.getCity(),
                            location.getCountry().getCountryName()
                    );
                })
                .toList();
    }

    // Create a new region
    public RegionResponse createRegion(RegionRequest request) {

        if (regionRepository.existsById(request.regionId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Region already exists with ID: " + request.regionId()
            );
        }

        Region region = new Region();
        region.setRegionId(request.regionId());
        region.setRegionName(request.regionName());

        Region savedRegion = regionRepository.save(region);

        return new RegionResponse(
                savedRegion.getRegionId(),
                savedRegion.getRegionName()
        );
    }

    public RegionResponse updateRegion(
            BigDecimal id,
            RegionUpdateRequest request) {

        Region region = regionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Region not found with ID: " + id
                ));

        region.setRegionName(request.regionName());

        Region updatedRegion = regionRepository.save(region);

        return new RegionResponse(
                updatedRegion.getRegionId(),
                updatedRegion.getRegionName()
        );
    }
}
