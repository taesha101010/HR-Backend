package com.hr.service;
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

@Service
@Transactional(readOnly = true)
public class JobsEmployeesService {

    private final JobRepository jobRepository;
    private final EmployeeRepository employeeRepository;

    public JobsEmployeesService(
            JobRepository jobRepository,
            EmployeeRepository employeeRepository) {
        this.jobRepository = jobRepository;
        this.employeeRepository = employeeRepository;
    }

    private Job findJobById(String jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found"
                ));
    }

    private JobDTO convertToJobDTO(Job job) {
        return new JobDTO(
                job.getJobId(),
                job.getJobTitle(),
                job.getMinSalary(),
                job.getMaxSalary()
        );
    }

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

    public List<JobDTO> getAllJobs() {
        return jobRepository.findAll()
                .stream()
                .map(this::convertToJobDTO)
                .toList();
    }

    public List<EmployeeDTO> getEmployees() {
        return employeeRepository.findByOrderByEmployeeIdAsc(Pageable.unpaged())
                .stream()
                .map(this::convertToEmployeeDTO)
                .toList();
    }

    private void badRequest(String message) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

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

    @Transactional
    public JobDTO save(
            String jobId,
            JobDTO jobDTO,
            boolean create) {
        if (jobDTO == null) {
            badRequest("Job details are required");
        }

        String normalizedJobId;
        if (create) {
            normalizedJobId = jobDTO.getJobId() == null
                    ? ""
                    : jobDTO.getJobId().trim().toUpperCase(Locale.ROOT);

            if (!normalizedJobId.matches("[A-Z0-9_]{1,10}")) {
                badRequest("Invalid job ID");
            }

            if (jobRepository.existsById(normalizedJobId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Job already exists"
                );
            }
        } else {
            normalizedJobId = jobId == null
                    ? ""
                    : jobId.trim().toUpperCase(Locale.ROOT);

            if (!normalizedJobId.matches("[A-Z0-9_]{1,10}")) {
                badRequest("Invalid job ID");
            }

            if (jobDTO.getJobId() != null && !jobDTO.getJobId().isBlank()) {
                String bodyJobId = jobDTO.getJobId().trim().toUpperCase(Locale.ROOT);
                if (!normalizedJobId.equals(bodyJobId)) {
                    badRequest("Job ID in path and body do not match");
                }
            }
        }

        String jobTitle = jobDTO.getJobTitle() == null
                ? ""
                : jobDTO.getJobTitle().trim();

        if (jobTitle.isEmpty() || jobTitle.length() > 35) {
            badRequest("Job title must be 1-35 characters");
        }

        validateAmount(jobDTO.getMinSalary(), 0, new BigDecimal("999999"));
        validateAmount(jobDTO.getMaxSalary(), 0, new BigDecimal("999999"));

        if (jobDTO.getMinSalary() != null
                && jobDTO.getMaxSalary() != null
                && jobDTO.getMinSalary().compareTo(jobDTO.getMaxSalary()) > 0) {
            badRequest("Minimum salary cannot exceed maximum salary");
        }

        Job job = create ? new Job() : findJobById(normalizedJobId);

        job.setJobId(normalizedJobId);
        job.setJobTitle(jobTitle);
        job.setMinSalary(jobDTO.getMinSalary());
        job.setMaxSalary(jobDTO.getMaxSalary());

        Job savedJob = jobRepository.saveAndFlush(job);
        return convertToJobDTO(savedJob);
    }
}