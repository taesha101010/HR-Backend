package com.hr.service;

import com.hr.dto.member5.AssignmentRequest;
import com.hr.dto.member5.EmployeeDTO;
import com.hr.dto.member5.JobDTO;
import com.hr.entity.Employee;
import com.hr.entity.Job;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.JobRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

// Marks this class as a Spring service component.
// All business logic related to Jobs and Employees is handled here.
@Service
@Transactional(readOnly = true)
public class JobsEmployeesService {

    // Repositories used to communicate with the database
    private final JobRepository jobRepository;
    private final EmployeeRepository employeeRepository;

    // Constructor injection for repository dependencies
    public JobsEmployeesService(
            JobRepository jobRepository,
            EmployeeRepository employeeRepository) {
        this.jobRepository = jobRepository;
        this.employeeRepository = employeeRepository;
    }

    // Find a job using its ID.
    // If the job does not exist, return HTTP 404 Not Found.
    private Job findJobById(String jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found"
                ));
    }

    // Convert Job entity into JobDTO.
    // DTO is returned to the client instead of exposing the entity directly.
    private JobDTO convertToJobDTO(Job job) {
        return new JobDTO(
                job.getJobId(),
                job.getJobTitle(),
                job.getMinSalary(),
                job.getMaxSalary()
        );
    }

    // Convert Employee entity into EmployeeDTO.
    // Include related Job and Department information.
    private EmployeeDTO convertToEmployeeDTO(Employee employee) {
        return new EmployeeDTO(
                employee.getEmployeeId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPhoneNumber(),
                employee.getHireDate(),
                employee.getSalary(),
                employee.getCommissionPct(),
                employee.getJob() == null ? null : employee.getJob().getJobId(),
                employee.getJob() == null ? null : employee.getJob().getJobTitle(),
                employee.getDepartment() == null ? null : employee.getDepartment().getDepartmentId(),
                employee.getDepartment() == null ? null : employee.getDepartment().getDepartmentName()
        );
    }

    // Retrieve all jobs from the database and convert them into JobDTO objects.
    public List<JobDTO> getAllJobs() {
        return jobRepository.findAll()
                .stream()
                .map(this::convertToJobDTO)
                .toList();
    }

    // Retrieve all employees in employee ID order.
    // Convert each employee into EmployeeDTO before returning the list.
    public List<EmployeeDTO> getEmployees() {
        return employeeRepository.findByOrderByEmployeeIdAsc(Pageable.unpaged())
                .stream()
                .map(this::convertToEmployeeDTO)
                .toList();
    }

    // Throw HTTP 400 Bad Request when the input data is invalid.
    private void badRequest(String message) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

    // Validate salary amounts.
    // Check that the amount is not negative, does not exceed the allowed
    // decimal places, and does not exceed the maximum permitted value.
    private void validateAmount(
            BigDecimal amount,
            int scale,
            BigDecimal maximum) {
        if (amount != null &&
                (amount.signum() < 0
                        || amount.stripTrailingZeros().scale() > scale
                        || amount.compareTo(maximum) > 0)) {
            badRequest("Invalid salary amount");
        }
    }

    // Create a new job or update an existing job.
    // Validate job ID, title, and salary limits before saving.
    @Transactional
    public JobDTO save(
            String jobId,
            JobDTO jobDTO,
            boolean create) {

        // Check whether job details were provided.
        if (jobDTO == null) {
            badRequest("Job details are required");
        }

        String normalizedJobId;
        // Handle job creation.
        if (create) {
            // Remove extra spaces and convert job ID to uppercase.
            normalizedJobId = jobDTO.getJobId() == null
                    ? ""
                    : jobDTO.getJobId().trim().toUpperCase(Locale.ROOT);

            // Allow only uppercase letters, numbers, and underscores.
            // Job ID must contain between 1 and 10 characters.
            if (!normalizedJobId.matches("[A-Z][A-Z0-9_]{0,9}")) {
                badRequest("Job ID must start with a letter and contain only uppercase letters, numbers and underscores.");
            }

            // Check whether the job ID already exists.
            if (jobRepository.existsById(normalizedJobId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Job already exists"
                );
            }
        } else {
            // Handle updating an existing job using the path ID.
            normalizedJobId = jobId == null
                    ? ""
                    : jobId.trim().toUpperCase(Locale.ROOT);

            // Validate the job ID from the URL.
            if (!normalizedJobId.matches("[A-Z][A-Z0-9_]{0,9}")) {
                badRequest("Invalid job ID");
            }

            // If the request body also contains a job ID,
            // check that it matches the ID in the URL.
            if (jobDTO.getJobId() != null && !jobDTO.getJobId().isBlank()) {
                String bodyJobId = jobDTO.getJobId().trim().toUpperCase(Locale.ROOT);
                if (!normalizedJobId.equals(bodyJobId)) {
                    badRequest("Job ID in path and body do not match");
                }
            }
        }

        // Remove extra spaces from the job title.
        String jobTitle = jobDTO.getJobTitle() == null
                ? ""
                : jobDTO.getJobTitle().trim();

        // Validate job title length and allowed characters.
        if (!jobTitle.matches("[A-Za-z][A-Za-z0-9 /-]{2,34}")) {
            badRequest("Job title must contain 3-35 characters and start with a letter. Only letters, numbers, spaces, hyphens and slashes are allowed.");
        }

        // Both salary fields are mandatory.
        if (jobDTO.getMinSalary() == null || jobDTO.getMaxSalary() == null) {
            badRequest("Minimum and maximum salaries are required");
        }

       // Validate minimum and maximum salary values.
        validateAmount(jobDTO.getMinSalary(), 0, new BigDecimal("999999"));
        validateAmount(jobDTO.getMaxSalary(), 0, new BigDecimal("999999"));

        // Minimum salary cannot be greater than maximum salary.
        if (jobDTO.getMinSalary().compareTo(jobDTO.getMaxSalary()) > 0) {
            badRequest("Minimum salary cannot exceed maximum salary");
        }

        // Create a new Job object or retrieve the existing job for updating.
        Job job = create ? new Job() : findJobById(normalizedJobId);

        // Set the validated job details.
        job.setJobId(normalizedJobId);
        job.setJobTitle(jobTitle);
        job.setMinSalary(jobDTO.getMinSalary());
        job.setMaxSalary(jobDTO.getMaxSalary());

        // Save the job in the database and return the saved data as a DTO.
        Job savedJob = jobRepository.saveAndFlush(job);
        return convertToJobDTO(savedJob);
    }


    // Assign or reassign an existing employee to a target job.
    // Validate employee, job, and salary before updating the employee record.
    @Transactional
    public void assign(AssignmentRequest request) {

        // Check whether employee ID and job ID are provided.
        if (request == null
                || request.employeeId() == null
                || request.jobId() == null
                || request.jobId().isBlank()) {

            badRequest("Employee and job are required");
        }

        // Normalize the job ID by removing spaces and converting it to uppercase.
        String normalizedJobId = request.jobId().trim().toUpperCase(Locale.ROOT);

        // Find the target job in the database.
        Job job = findJobById(normalizedJobId);

        // Find the employee using employee ID.
        // If the employee does not exist, return HTTP 404 Not Found.
        Employee employee = employeeRepository
                .findById(request.employeeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee not found"
                ));

        // If a new salary is not provided, retain the employee's current salary.
        BigDecimal salary = request.salary() == null
                ? employee.getSalary()
                : request.salary();

        // Validate the salary amount.
        // Employee salary supports up to two decimal places.
        validateAmount(
                salary,
                2,
                new BigDecimal("999999.99")
        );

        // Check whether the salary falls within the target job's salary range.
        if (salary == null
                || (job.getMinSalary() != null
                && salary.compareTo(job.getMinSalary()) < 0)
                || (job.getMaxSalary() != null
                && salary.compareTo(job.getMaxSalary()) > 0)) {

            badRequest("Salary must be within target job range");
        }

        // Update the employee's job and salary.
        employee.setJob(job);
        employee.setSalary(salary);

        // Save the updated employee record in the database.
        employeeRepository.save(employee);
    }
}
