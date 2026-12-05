package com.hr.service;

import com.hr.dto.member1.request.CreateDepartmentRequest;
import com.hr.dto.member1.request.UpdateDepartmentRequest;
import com.hr.dto.member1.response.*;
import com.hr.entity.Department;
import com.hr.entity.Employee;
import com.hr.entity.Location;
import com.hr.exception.DepartmentNotFoundException;
import com.hr.exception.DuplicateDepartmentException;
import com.hr.repository.DepartmentRepository;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.LocationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
public class DepartmentService {

    private static final int PAGE_SIZE = 5;

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final LocationRepository locationRepository;

    public DepartmentService(
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            LocationRepository locationRepository) {

        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.locationRepository = locationRepository;
    }

    // API 1 & 2: List and search departments

    @Transactional(readOnly = true)
    public DepartmentPageResponse getAllDepartments(
            int page,
            String search) {

        validatePage(page);

        Pageable pageable = PageRequest.of(
                page,
                PAGE_SIZE,
                Sort.by("departmentId").ascending()
        );

        Page<Department> result;

        if (search == null || search.isBlank()) {
            result = departmentRepository.findAll(pageable);
        } else {
            result = departmentRepository
                    .findByDepartmentNameContainingIgnoreCase(
                            search.trim(),
                            pageable
                    );
        }

        List<DepartmentResponse> departments =
                result.getContent()
                        .stream()
                        .map(this::mapDepartment)
                        .toList();

        return new DepartmentPageResponse(
                departments,
                result.getNumber(),
                result.getTotalPages(),
                result.getTotalElements(),
                result.getSize(),
                result.isFirst(),
                result.isLast()
        );
    }

    // API 3: Get department by ID

    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(
            BigDecimal departmentId) {

        Department department =
                findDepartmentOrThrow(departmentId);

        return mapDepartment(department);
    }

    // API 4: Create department

    @Transactional
    public DepartmentResponse createDepartment(
            CreateDepartmentRequest request) {

        BigDecimal departmentId = request.departmentId();

        if (departmentRepository.existsById(departmentId)) {
            throw new IllegalArgumentException(
                    "Department ID already exists: " + departmentId
            );
        }

        String name = request.departmentName().trim();

        checkDuplicateName(name, null);

        Department department = new Department();

        department.setDepartmentId(departmentId);
        department.setDepartmentName(name);

        department.setManagerId(
                validateManager(request.managerId())
        );

        department.setLocation(
                resolveLocation(request.locationId())
        );

        Department saved = departmentRepository.saveAndFlush(
                department
        );

        return mapDepartment(saved);
    }

    // API 5: Update department

    @Transactional
    public DepartmentResponse updateDepartment(
            BigDecimal departmentId,
            UpdateDepartmentRequest request) {

        Department department =
                findDepartmentOrThrow(departmentId);

        String name = request.departmentName().trim();

        checkDuplicateName(name, departmentId);

        department.setDepartmentName(name);

        department.setManagerId(
                validateManager(request.managerId())
        );

        department.setLocation(
                resolveLocation(request.locationId())
        );

        Department updated = departmentRepository.saveAndFlush(
                department
        );

        return mapDepartment(updated);
    }

    // API 6: Get employees in a department

    @Transactional(readOnly = true)
    public DepartmentEmployeePageResponse getEmployeesByDepartment(
            BigDecimal departmentId,
            int page) {

        validatePage(page);

        findDepartmentOrThrow(departmentId);

        Pageable pageable = PageRequest.of(
                page,
                PAGE_SIZE,
                Sort.by("employeeId").ascending()
        );

        Page<Employee> result =
                employeeRepository.findByDepartment_DepartmentId(
                        departmentId,
                        pageable
                );

        List<DepartmentEmployeeResponse> employees =
                result.getContent()
                        .stream()
                        .map(this::mapEmployee)
                        .toList();

        return new DepartmentEmployeePageResponse(
                employees,
                result.getNumber(),
                result.getTotalPages(),
                result.getTotalElements(),
                result.getSize(),
                result.isFirst(),
                result.isLast()
        );
    }

    // Helper: Find department

    private Department findDepartmentOrThrow(
            BigDecimal departmentId) {

        return departmentRepository.findById(departmentId)
                .orElseThrow(() ->
                        new DepartmentNotFoundException(departmentId)
                );
    }

    // Helper: Validate pagination

    private void validatePage(int page) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }
    }

    // Helper: Check duplicate department name

    private void checkDuplicateName(
            String name,
            BigDecimal currentDepartmentId) {

        boolean duplicate = departmentRepository.findAll()
                .stream()
                .anyMatch(department ->
                        department.getDepartmentName()
                                .equalsIgnoreCase(name)
                                && !Objects.equals(
                                department.getDepartmentId(),
                                currentDepartmentId
                        )
                );

        if (duplicate) {
            throw new DuplicateDepartmentException(name);
        }
    }

    // Helper: Validate manager foreign key

    private BigDecimal validateManager(BigDecimal managerId) {

        if (managerId == null) {
            return null;
        }

        if (!employeeRepository.existsById(managerId)) {
            throw new IllegalArgumentException(
                    "Manager employee not found: " + managerId
            );
        }

        return managerId;
    }

    // Helper: Resolve location foreign key

    private Location resolveLocation(BigDecimal locationId) {

        if (locationId == null) {
            return null;
        }

        return locationRepository.findById(locationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Location not found: " + locationId
                        )
                );
    }

    // Helper: Map Department entity to response DTO

    private DepartmentResponse mapDepartment(
            Department department) {

        String managerName = null;

        if (department.getManagerId() != null) {

            managerName = employeeRepository
                    .findById(department.getManagerId())
                    .map(this::getFullName)
                    .orElse(null);
        }

        String locationName =
                department.getLocation() == null
                        ? null
                        : department.getLocation().getCity();

        return new DepartmentResponse(
                department.getDepartmentId(),
                department.getDepartmentName(),
                managerName,
                locationName
        );
    }

    // Helper: Map Employee entity to response DTO

    private DepartmentEmployeeResponse mapEmployee(
            Employee employee) {

        String jobTitle =
                employee.getJob() == null
                        ? null
                        : employee.getJob().getJobTitle();

        return new DepartmentEmployeeResponse(
                getFullName(employee),
                employee.getEmail(),
                jobTitle,
                null
        );
    }

    // Helper: Employee full name

    private String getFullName(Employee employee) {

        String firstName =
                employee.getFirstName() == null
                        ? ""
                        : employee.getFirstName();

        String lastName =
                employee.getLastName() == null
                        ? ""
                        : employee.getLastName();

        return (firstName + " " + lastName).trim();
    }
}
