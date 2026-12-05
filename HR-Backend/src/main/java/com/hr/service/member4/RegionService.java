
package com.hr.service.member4;

import com.hr.dto.member4.response.RegionResponse;
import com.hr.dto.member4.response.RegionEmployeeResponse;
import com.hr.entity.Region;
import com.hr.entity.Employee;
import com.hr.entity.Department;
import com.hr.entity.Location;
import com.hr.repository.RegionRepository;
import com.hr.repository.EmployeeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RegionService {

    private final RegionRepository regionRepository;
    private final EmployeeRepository employeeRepository;

    public RegionService(
            RegionRepository regionRepository,
            EmployeeRepository employeeRepository) {
        this.regionRepository = regionRepository;
        this.employeeRepository = employeeRepository;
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

    // Get all employees working in a region
    @Transactional(readOnly = true)
    public List<RegionEmployeeResponse> getEmployeesByRegion(BigDecimal regionId) {

        // Check whether region exists
        if (!regionRepository.existsById(regionId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Region not found with ID: " + regionId
            );
        }

        // Fetch employees and filter by region
        List<Employee> employees = employeeRepository.findAll()
                .stream()
                .filter(employee -> employee.getDepartment() != null)
                .filter(employee -> employee.getDepartment().getLocation() != null)
                .filter(employee -> employee.getDepartment()
                        .getLocation().getCountry() != null)
                .filter(employee -> employee.getDepartment()
                        .getLocation().getCountry().getRegion() != null)
                .filter(employee -> employee.getDepartment()
                        .getLocation().getCountry()
                        .getRegion().getRegionId().compareTo(regionId) == 0)
                .toList();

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



}
