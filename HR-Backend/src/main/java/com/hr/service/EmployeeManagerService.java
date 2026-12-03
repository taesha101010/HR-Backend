package com.hr.service;

import com.hr.dto.member3.EmployeeManagerResponse;
import com.hr.entity.Employee;
import com.hr.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeManagerService {

    private final EmployeeRepository employeeRepository;

    public EmployeeManagerService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<EmployeeManagerResponse> getAllEmployees() {

        return employeeRepository.findAll()
                .stream()
                .map(this::convertEmployeeData)
                .toList();
    }

    private EmployeeManagerResponse convertEmployeeData(Employee employee) {

        String employeeName =
                ((employee.getFirstName() == null ? "" : employee.getFirstName())
                        + " "
                        + employee.getLastName()).trim();

        return new EmployeeManagerResponse(
                employeeName,
                employee.getManager() == null
                        ? null
                        : employee.getManager().getEmployeeId(),
                employee.getDepartment() == null
                        ? null
                        : employee.getDepartment().getDepartmentName()
        );
    }
}