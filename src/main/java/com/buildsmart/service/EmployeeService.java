package com.buildsmart.service;

import com.buildsmart.dto.EmployeeDto;
import com.buildsmart.dto.EmployeeStatisticsDto;

import java.util.List;

public interface EmployeeService {
    EmployeeDto create(EmployeeDto dto);
    List<EmployeeDto> getAll();
    EmployeeDto getById(Long id);
    EmployeeDto update(Long id, EmployeeDto dto);
    void delete(Long id);
    EmployeeStatisticsDto getStatistics();
    List<EmployeeDto> searchByName(String name);
    List<EmployeeDto> filterByRole(String jobRole);
    List<EmployeeDto> searchAndFilter(String name, String jobRole);
    List<EmployeeDto> findByDepartment(String department);
    EmployeeDto getByEmployeeId(String employeeId);
}
