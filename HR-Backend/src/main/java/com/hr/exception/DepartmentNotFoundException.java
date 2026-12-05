package com.hr.exception;

import java.math.BigDecimal;

public class DepartmentNotFoundException
        extends RuntimeException {

    public DepartmentNotFoundException(BigDecimal departmentId) {
        super("Department not found with ID: " + departmentId);
    }
}
