package com.hr.repository;

import com.hr.entity.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface DepartmentRepository
        extends JpaRepository<Department, BigDecimal> {

    // Search departments by name with pagination
    Page<Department> findByDepartmentNameContainingIgnoreCase(
            String departmentName,
            Pageable pageable
    );

}
