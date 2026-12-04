package com.hr.controller.rest;

import com.hr.dto.member2.*;
import com.hr.service.member2.EmployeeJobHistoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/employees")
public class EmployeeJobHistoryRestController {
    private final EmployeeJobHistoryService service;

    public EmployeeJobHistoryRestController(EmployeeJobHistoryService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<EmployeeListResponse> list(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return service.list(page, size);
    }

    @GetMapping("/{employeeId}")
    public EmployeeResponse get(@PathVariable BigDecimal employeeId) {
        return service.get(employeeId);
    }

    @GetMapping("/{employeeId}/job-history")
    public PageResponse<JobHistoryResponse> jobHistory(@PathVariable BigDecimal employeeId,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        return service.jobHistory(employeeId, page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return service.create(request);
    }

    @PutMapping("/{employeeId}")
    public EmployeeResponse update(@PathVariable BigDecimal employeeId,
                                   @Valid @RequestBody EmployeeRequest request) {
        return service.update(employeeId, request);
    }
}
