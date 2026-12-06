package com.hr.service;

import com.hr.dto.member3.EmployeeManagerResponse;
import com.hr.entity.Employee;
import com.hr.repository.EmployeeRepository;
import com.hr.exception.member3.EmployeeNotFoundException;
import com.hr.exception.member3.InvalidManagerException;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class EmployeeManagerService {

    private final EmployeeRepository repository;

    public EmployeeManagerService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public List<EmployeeManagerResponse> getAllEmployees() {

        List<Employee> employees =
                repository.findAllByOrderByEmployeeIdAsc();

        Map<BigDecimal, Long> counts = new HashMap<>();

        for (Employee e : employees) {

            if (e.getManager() != null) {
                counts.merge(
                        e.getManager().getEmployeeId(),
                        1L,
                        Long::sum
                );
            }
        }

        return employees.stream()
                .map(e -> new EmployeeManagerResponse(

                        e.getEmployeeId(),

                        name(e),

                        e.getEmail(),

                        e.getManager() == null
                                ? null
                                : e.getManager().getEmployeeId(),

                        e.getManager() == null
                                ? null
                                : name(e.getManager()),

                        e.getDepartment() == null
                                ? null
                                : e.getDepartment().getDepartmentName(),

                        counts.getOrDefault(
                                e.getEmployeeId(), 0L)

                )).toList();
    }

    private String name(Employee e) {

        return ((e.getFirstName() == null
                ? "" : e.getFirstName())
                + " " + e.getLastName()).trim();
    }

    public void updateManager(BigDecimal id, BigDecimal managerId) {

        Employee employee = find(id);

        if (managerId != null && id.compareTo(managerId) == 0) {

            throw new InvalidManagerException(
                    "An employee cannot be their own manager."
            );
        }

        Employee manager = managerId == null
                ? null : find(managerId);

        Set<BigDecimal> visited = new HashSet<>();

        Employee current = manager;

        while (current != null) {

            BigDecimal currentId = current.getEmployeeId();

            if (currentId.compareTo(id) == 0
                    || !visited.add(currentId.stripTrailingZeros())) {

                throw new InvalidManagerException(
                        "Circular manager relationship is not allowed."
                );
            }

            current = find(currentId).getManager();
        }

        employee.setManager(manager);

        repository.save(employee);
    }

    private Employee find(BigDecimal id) {

        return repository.findByEmployeeId(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found: " + id
                        ));
    }
}