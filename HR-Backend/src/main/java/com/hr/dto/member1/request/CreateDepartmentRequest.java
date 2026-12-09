
package com.hr.dto.member1.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateDepartmentRequest(

        @NotNull(message = "Department ID is required")
        @Positive(message = "Department ID must be positive")
        @Digits(integer = 4, fraction = 0)
        BigDecimal departmentId,

        @NotBlank(message = "Department name is required")
        @Size(max = 30, message = "Department name cannot exceed 30 characters")
        @Pattern(
                regexp = "^[A-Za-z ]+$",
                message = "Department name must contain only letters and spaces"
        )
        String departmentName,

        @Positive(message = "Manager ID must be positive")
        @Digits(integer = 6, fraction = 0)
        BigDecimal managerId,

        @Positive(message = "Location ID must be positive")
        @Digits(integer = 4, fraction = 0)
        BigDecimal locationId

) {
}
