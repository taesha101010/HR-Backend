package com.hr.repository;

import com.hr.entity.JobHistory;
import com.hr.entity.JobHistoryId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;

@Repository
public interface JobHistoryRepository extends JpaRepository<JobHistory, JobHistoryId> {
    @EntityGraph(attributePaths = {"job", "department"})
    Page<JobHistory> findById_EmployeeIdOrderById_StartDateDesc(BigDecimal employeeId, Pageable pageable);
}
