package com.hr.repository;

import com.hr.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, BigDecimal> {
    @EntityGraph(attributePaths = {"manager", "job", "department"})
    Page<Employee> findByOrderByEmployeeIdAsc(Pageable pageable);

    @EntityGraph(attributePaths = {"job"})
    Page<Employee> findByDepartment_DepartmentId(
            BigDecimal departmentId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"manager", "job", "department"})
    Optional<Employee> findByEmployeeId(BigDecimal employeeId);

    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndEmployeeIdNot(String email, BigDecimal employeeId);

    //get the employees by region id
    @Query("""
    SELECT e FROM Employee e
    JOIN e.department d
    JOIN d.location l
    JOIN l.country c
    WHERE c.region.regionId = :regionId
    """)
    List<Employee> findEmployeesByRegionId(
            @Param("regionId") BigDecimal regionId
    );


}
