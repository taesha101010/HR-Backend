package com.hr.controller.rest;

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

@RestController
@RequestMapping("/api")
public class JobsEmployeesRestController {

    private final JobsEmployeesService jobsEmployeesService;

    public JobsEmployeesRestController(JobsEmployeesService jobsEmployeesService) {
        this.jobsEmployeesService = jobsEmployeesService;
    }

    @GetMapping("/jobs")
    public List<JobDTO> getAllJobs() {
        return jobsEmployeesService.getAllJobs();
    }

    @GetMapping("/job-management/employees")
    public List<EmployeeDTO> getAllEmployees() {
        return jobsEmployeesService.getEmployees();
    }

    @PostMapping("/jobs")
    @ResponseStatus(HttpStatus.CREATED)
    public JobDTO createJob(@RequestBody JobDTO jobDTO) {
        return jobsEmployeesService.save(null, jobDTO, true);
    }

    @PutMapping("/jobs/{id}")
    public JobDTO updateJob(
            @PathVariable("id") String jobId,
            @RequestBody JobDTO jobDTO) {
        return jobsEmployeesService.save(jobId, jobDTO, false);
    }
}


