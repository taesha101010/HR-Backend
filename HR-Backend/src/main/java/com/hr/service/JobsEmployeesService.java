package com.hr.service;

import com.hr.entity.Job;
import com.hr.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobsEmployeesService {

    private final JobRepository jobRepository;

    public JobsEmployeesService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }
}