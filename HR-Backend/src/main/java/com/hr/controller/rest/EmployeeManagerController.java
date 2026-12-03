package com.hr.controller.rest;

import com.hr.dto.member3.EmployeeManagerResponse;
import com.hr.service.EmployeeManagerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/employee")
public class EmployeeManagerController {

    private final EmployeeManagerService employeeService;

    public EmployeeManagerController(EmployeeManagerService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<EmployeeManagerResponse> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

}