package com.buildsmart.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeStatisticsDto {
    private long totalEmployees;
    private long activeEmployees;
    private long newThisMonth;
    private long totalJobRoles;
}
