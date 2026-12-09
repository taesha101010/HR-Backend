package com.hr.controller.rest;

import jakarta.validation.Valid;
import com.hr.dto.member5.AssignmentRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;
import com.hr.dto.member5.EmployeeDTO;
import com.hr.dto.member5.JobDTO;
import com.hr.service.JobsEmployeesService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


// REST Controller responsible for handling Jobs and Employees API requests.
@RestController
@RequestMapping("/api")
public class JobsEmployeesRestController {

    // Service layer used to execute business logic.
    private final JobsEmployeesService jobsEmployeesService;

    // Constructor injection to connect the service with the controller.
    public JobsEmployeesRestController(JobsEmployeesService jobsEmployeesService) {
        this.jobsEmployeesService = jobsEmployeesService;
    }

    // API to retrieve all jobs from the database.
    @GetMapping("/jobs")
    public List<JobDTO> getAllJobs() {
        return jobsEmployeesService.getAllJobs();
    }

    // API to retrieve all employees with their job and department details.
    @GetMapping("/job-management/employees")
    public List<EmployeeDTO> getAllEmployees() {
        return jobsEmployeesService.getEmployees();
    }

    // API to create a new job.
    // Returns HTTP 201 Created when the job is successfully created.
    @PostMapping("/jobs")
    @ResponseStatus(HttpStatus.CREATED)
    public JobDTO createJob(@Valid @RequestBody JobDTO jobDTO) {
        return jobsEmployeesService.save(null, jobDTO, true);
    }

    // API to update an existing job using its job ID.
    @PutMapping("/jobs/{id}")
    public JobDTO updateJob(
            @PathVariable("id") String jobId,
            @Valid @RequestBody JobDTO jobDTO) {
        return jobsEmployeesService.save(jobId, jobDTO, false);
    }


    // API to assign or reassign an existing employee to a job.
    // Employee ID, Job ID, and optional salary are received in the request body.
    // Returns HTTP 204 No Content when the assignment is successful.
    @PostMapping("/job-management/assign-job")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignEmployee(
            @RequestBody AssignmentRequest request) {

        jobsEmployeesService.assign(request);
    }

    // Handle exceptions thrown by the service layer.
    // Return the appropriate HTTP status and error message as JSON
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleException(
            ResponseStatusException exception) {

        // Get the exception message.
        String message = exception.getReason() == null
                ? "Request failed"
                : exception.getReason();

        // Return the error message with its corresponding HTTP status.
        return ResponseEntity
                .status(exception.getStatusCode())
                .body(Map.of("message", message));
    }

}


