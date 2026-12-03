package com.hr.controller.rest;

import com.hr.entity.Department;
import com.hr.service.DepartmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping("api/departments")
@RestController
public class DepartmentController {
    private final DepartmentService departmentService;

    public DepartmentController (DepartmentService departmentService){
        this.departmentService = departmentService;
    }
    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartment(){
        List <Department> department = departmentService.getAllDepartment();
        return ResponseEntity.ok(department);
    }
}
