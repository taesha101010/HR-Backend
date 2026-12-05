package com.hr.dto.member5;

import java.math.BigDecimal;

// DTO used to receive employee job assignment details from the API request.
public record AssignmentRequest(

        // ID of the employee who needs a job assignment.
        BigDecimal employeeId,

        // ID of the target job to which the employee will be assigned.
        String jobId,

        // New salary for the employee (optional).
        // If not provided, the employee's existing salary is retained.
        BigDecimal salary

) {
}
