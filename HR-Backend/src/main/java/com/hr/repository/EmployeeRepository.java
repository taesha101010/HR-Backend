package com.hr.repository;

import com.hr.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, BigDecimal> {

    @EntityGraph(attributePaths = {"manager", "job", "department"})
    Page<Employee> findByOrderByEmployeeIdAsc(Pageable pageable);

    // Added: Required by EmployeeManagerService
    @EntityGraph(attributePaths = {"manager", "job", "department"})
    List<Employee> findAllByOrderByEmployeeIdAsc();

    @EntityGraph(attributePaths = {"job"})
    Page<Employee> findByDepartment_DepartmentId(
            BigDecimal departmentId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"manager", "job", "department"})
    Optional<Employee> findByEmployeeId(BigDecimal employeeId);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndEmployeeIdNot(
            String email,
            BigDecimal employeeId
    );

    @EntityGraph(attributePaths = {
            "job",
            "department",
            "department.location",
            "department.location.country"
    })
    List<Employee> findByDepartment_Location_Country_Region_RegionId(
            BigDecimal regionId
    );
}
