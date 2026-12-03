package com.hr.controller.rest;

import com.hr.entity.Job;
import com.hr.service.JobsEmployeesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobsEmployeesRestController {

    private final JobsEmployeesService jobsEmployeesService;

    public JobsEmployeesRestController(JobsEmployeesService jobsEmployeesService) {
        this.jobsEmployeesService = jobsEmployeesService;
    }

    @GetMapping
    public ResponseEntity<List<Job>> getAllJobs() {
        List<Job> jobs = jobsEmployeesService.getAllJobs();
        return ResponseEntity.ok(jobs);
    }
}