package com.hr.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class JobHistoryId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "employee_id", precision = 6, scale = 0,
            nullable = false)
    private BigDecimal employeeId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
}
