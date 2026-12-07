package com.hr.exception.member3;

import com.hr.controller.rest.EmployeeManagerController;
import com.hr.dto.member3.EmployeeManagerErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice(
        assignableTypes = EmployeeManagerController.class
)
public class EmployeeManagerExceptionHandler {

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<EmployeeManagerErrorResponse>
    notFound(EmployeeNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new EmployeeManagerErrorResponse(
                        404, ex.getMessage()));
    }

    @ExceptionHandler(InvalidManagerException.class)
    public ResponseEntity<EmployeeManagerErrorResponse>
    invalidManager(InvalidManagerException ex) {

        return ResponseEntity.badRequest()
                .body(new EmployeeManagerErrorResponse(
                        400, ex.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<EmployeeManagerErrorResponse>
    invalidRequest(HttpMessageNotReadableException ex) {

        return ResponseEntity.badRequest()
                .body(new EmployeeManagerErrorResponse(
                        400, "Provide a valid manager request."));
    }
}