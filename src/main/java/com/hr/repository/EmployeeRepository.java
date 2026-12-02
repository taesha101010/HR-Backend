package com.hr.repository;

import com.hr.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface EmployeeRepository
        extends JpaRepository<Employee, BigDecimal> {
}
