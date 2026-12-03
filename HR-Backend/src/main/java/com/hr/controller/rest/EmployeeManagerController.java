package com.hr.controller.rest;

import com.hr.service.EmployeeManagerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeManagerController {

    private final EmployeeManagerService employeeService;

    public EmployeeManagerController(EmployeeManagerService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<Map<String, Object>> getAllEmployees() {
        return employeeService.getAllEmployees();
    }
}