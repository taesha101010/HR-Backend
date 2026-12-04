package com.hr.service.member2;

import com.hr.dto.member2.*;
import com.hr.entity.*;
import com.hr.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class EmployeeJobHistoryService {
    private final EmployeeRepository employees;
    private final JobHistoryRepository history;
    private final JobRepository jobs;
    private final DepartmentRepository departments;
    private final EntityManager entityManager;

    public EmployeeJobHistoryService(EmployeeRepository employees, JobHistoryRepository history,
                                     JobRepository jobs, DepartmentRepository departments,
                                     EntityManager entityManager) {
        this.employees = employees;
        this.history = history;
        this.jobs = jobs;
        this.departments = departments;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeListResponse> list(int page, int size) {
        PageRequest pageable = pageRequest(page, size);
        Page<Employee> result = employees.findByOrderByEmployeeIdAsc(pageable);

        List<EmployeeListResponse> records = new ArrayList<>();
        long srNo = pageable.getOffset() + 1;

        for (Employee employee : result.getContent()) {
            records.add(toListResponse(employee, srNo++));
        }

        return new PageResponse<>(records, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    private EmployeeListResponse toListResponse(Employee employee, long srNo) {
        EmployeeResponse e = toResponse(employee);
        String employeeUrl = "/api/employees/" + employee.getEmployeeId().toPlainString();
        return new EmployeeListResponse(srNo, e.firstName(), e.lastName(),
                e.fullName(), e.email(), e.phoneNumber(), e.hireDate(), e.jobTitle(),
                e.salary(), e.commissionPct(), e.managerName(), e.departmentName(),
                employeeUrl, employeeUrl + "/job-history");
    }

    @Transactional(readOnly = true)
    public EmployeeResponse get(BigDecimal id) {
        return toResponse(requireEmployee(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<JobHistoryResponse> jobHistory(BigDecimal id, int page, int size) {
        PageRequest pageable = pageRequest(page, size);
        requireEmployee(id); // 404 for unknown employee, empty page for no history
        return PageResponse.from(history.findById_EmployeeIdOrderById_StartDateDesc(id, pageable)
                .map(h -> new JobHistoryResponse(h.getId().getStartDate(), h.getEndDate(),
                        h.getJob().getJobTitle(), h.getDepartment() == null ? null :
                        h.getDepartment().getDepartmentName())));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        BigDecimal id = request.employeeId();
        if (id == null) throw badRequest("employeeId is required for creation");
        if (employees.findByEmployeeId(id).isPresent()) throw conflict("Employee ID already exists");
        if (employees.existsByEmailIgnoreCase(request.email())) throw conflict("Email already exists");
        Employee employee = new Employee();
        employee.setEmployeeId(id);
        apply(employee, request);
        // Assigned IDs: persist performs an INSERT rather than an accidental upsert.
        try {
            entityManager.persist(employee);
            entityManager.flush();
        } catch (PersistenceException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Could not insert employee; check ID, email and database constraints", ex);
        }
        return toResponse(employee);
    }

    @Transactional
    public EmployeeResponse update(BigDecimal id, EmployeeRequest request) {
        if (request.employeeId() != null && request.employeeId().compareTo(id) != 0)
            throw badRequest("Employee ID cannot be changed");
        Employee employee = requireEmployee(id);
        if (employees.existsByEmailIgnoreCaseAndEmployeeIdNot(request.email(), id))
            throw conflict("Email already exists");
        apply(employee, request);
        return toResponse(employees.saveAndFlush(employee));
    }

    private void apply(Employee employee, EmployeeRequest request) {
        Job job = jobs.findById(request.jobId())
                .orElseThrow(() -> badRequest("Unknown jobId"));
        Department department = request.departmentId() == null ? null :
                departments.findById(request.departmentId())
                        .orElseThrow(() -> badRequest("Unknown departmentId"));
        Employee manager = request.managerId() == null ? null :
                employees.findByEmployeeId(request.managerId())
                        .orElseThrow(() -> badRequest("Unknown managerId"));
        // Do not allow self-management or a cycle in the reporting hierarchy.
        Set<BigDecimal> seen = new HashSet<>();
        for (Employee cursor = manager; cursor != null; cursor = cursor.getManager()) {
            BigDecimal current = cursor.getEmployeeId().stripTrailingZeros();
            if (current.compareTo(employee.getEmployeeId()) == 0 || !seen.add(current))
                throw badRequest("Manager assignment creates a reporting cycle");
        }
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setPhoneNumber(request.phoneNumber());
        employee.setHireDate(request.hireDate());
        employee.setJob(job);
        employee.setSalary(request.salary());
        employee.setCommissionPct(request.commissionPct());
        employee.setManager(manager);
        employee.setDepartment(department);
    }

    private Employee requireEmployee(BigDecimal id) {
        return employees.findByEmployeeId(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    private EmployeeResponse toResponse(Employee e) {
        Employee manager = e.getManager();
        Department department = e.getDepartment();
        return new EmployeeResponse(e.getEmployeeId(), e.getFirstName(), e.getLastName(),
                fullName(e), e.getEmail(), e.getPhoneNumber(), e.getHireDate(),
                e.getJob().getJobId(), e.getJob().getJobTitle(), e.getSalary(), e.getCommissionPct(),
                manager == null ? null : manager.getEmployeeId(),
                manager == null ? null : fullName(manager),
                department == null ? null : department.getDepartmentId(),
                department == null ? null : department.getDepartmentName());
    }

    private String fullName(Employee employee) {
        return ((employee.getFirstName() == null ? "" : employee.getFirstName()) +
                " " + employee.getLastName()).trim();
    }

    private PageRequest pageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw badRequest("page must be >= 0 and size must be between 1 and 100");
        return PageRequest.of(page, size);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
