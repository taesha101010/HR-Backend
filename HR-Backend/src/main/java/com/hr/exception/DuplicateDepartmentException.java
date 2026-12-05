package com.hr.exception;

public class DuplicateDepartmentException
        extends RuntimeException {

    public DuplicateDepartmentException(String departmentName) {
        super("Department already exists with name: " + departmentName);
    }
}
