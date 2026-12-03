package com.hr.dto.member2;

import java.time.LocalDate;

public record JobHistoryResponse(LocalDate startDate, LocalDate endDate,
                                 String jobTitle, String departmentName) {}
