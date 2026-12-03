package com.hr.repository;

import com.hr.entity.JobHistory;
import com.hr.entity.JobHistoryId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobHistoryRepository
        extends JpaRepository<JobHistory, JobHistoryId> {
}
