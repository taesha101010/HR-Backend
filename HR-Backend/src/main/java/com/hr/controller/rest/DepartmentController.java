package com.hr.controller.rest;

import com.hr.dto.member1.request.CreateDepartmentRequest;
import com.hr.dto.member1.request.UpdateDepartmentRequest;
import com.hr.dto.member1.response.DepartmentEmployeePageResponse;
import com.hr.dto.member1.response.DepartmentPageResponse;
import com.hr.dto.member1.response.DepartmentResponse;
import com.hr.service.DepartmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    // API 1 & 2: Get all departments / Search departments
    @GetMapping
    public ResponseEntity<DepartmentPageResponse> getAllDepartments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String search) {

        return ResponseEntity.ok(
                departmentService.getAllDepartments(page, search)
        );
    }

    // API 3: Get department by ID
    @GetMapping("/{departmentId}")
    public ResponseEntity<DepartmentResponse> getDepartmentById(
            @PathVariable BigDecimal departmentId) {

        return ResponseEntity.ok(
                departmentService.getDepartmentById(departmentId)
        );
    }

    // API 4: Add department
    @PostMapping
    public ResponseEntity<DepartmentResponse> createDepartment(
            @Valid @RequestBody CreateDepartmentRequest request) {

        DepartmentResponse response =
                departmentService.createDepartment(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // API 5: Update department
    @PutMapping("/{departmentId}")
    public ResponseEntity<DepartmentResponse> updateDepartment(
            @PathVariable BigDecimal departmentId,
            @Valid @RequestBody UpdateDepartmentRequest request) {

        return ResponseEntity.ok(
                departmentService.updateDepartment(
                        departmentId,
                        request
                )
        );
    }

    // API 6: Get employees belonging to a department
    @GetMapping("/{departmentId}/employees")
    public ResponseEntity<DepartmentEmployeePageResponse>
    getEmployeesByDepartment(
            @PathVariable BigDecimal departmentId,
            @RequestParam(defaultValue = "0") int page) {

        return ResponseEntity.ok(
                departmentService.getEmployeesByDepartment(
                        departmentId,
                        page
                )
        );
    }
}
