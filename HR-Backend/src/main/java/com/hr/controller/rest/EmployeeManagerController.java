package com.hr.controller.rest;

import com.hr.dto.member3.EmployeeManagerRequest;
import com.hr.dto.member3.EmployeeManagerResponse;
import com.hr.service.EmployeeManagerService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/employee")
public class EmployeeManagerController {

    private final EmployeeManagerService service;

    public EmployeeManagerController(
            EmployeeManagerService service) {
        this.service = service;
    }

    @GetMapping
    public List<EmployeeManagerResponse> getAllEmployees() {
        return service.getAllEmployees();
    }

    @PutMapping("/{id}/manager")
    public void updateManager(
            @PathVariable BigDecimal id,
            @RequestBody EmployeeManagerRequest request) {

        service.updateManager(id, request.managerId());
    }
}