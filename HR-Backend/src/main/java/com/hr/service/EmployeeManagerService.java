package com.hr.service;

import com.hr.entity.Employee;
import com.hr.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeManagerService {

    private final EmployeeRepository employeeRepository;

    public EmployeeManagerService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllEmployees() {

        return employeeRepository.findAll()
                .stream()
                .map(this::convertEmployeeData)
                .toList();
    }

    private Map<String, Object> convertEmployeeData(Employee employee) {

        Map<String, Object> employeeData = new LinkedHashMap<>();

        String employeeName =
                ((employee.getFirstName() == null ? "" : employee.getFirstName())
                        + " "
                        + employee.getLastName()).trim();

        employeeData.put("employeeName", employeeName);

        employeeData.put(
                "managerId",
                employee.getManager() == null
                        ? null
                        : employee.getManager().getEmployeeId()
        );

        employeeData.put(
                "department",
                employee.getDepartment() == null
                        ? null
                        : employee.getDepartment().getDepartmentName()
        );

        return employeeData;
    }
}