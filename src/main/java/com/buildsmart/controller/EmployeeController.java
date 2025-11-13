package com.buildsmart.controller;

import com.buildsmart.dto.EmployeeDto;
import com.buildsmart.dto.EmployeeStatisticsDto;
import com.buildsmart.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeService service;

    @PostMapping
    public ResponseEntity<?> createEmployee(@Valid @RequestBody EmployeeDto dto) {
        try {
            System.out.println("Received employee data: " + dto);
            EmployeeDto createdEmployee = service.create(dto);
            System.out.println("Employee created successfully: " + createdEmployee.getId());
            return ResponseEntity.ok(createdEmployee);
        } catch (Exception e) {
            System.err.println("Error creating employee: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body("Error creating employee: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<EmployeeDto>> getAllEmployees() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDto> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/employee-id/{employeeId}")
    public ResponseEntity<EmployeeDto> getEmployeeByEmployeeId(@PathVariable String employeeId) {
        return ResponseEntity.ok(service.getByEmployeeId(employeeId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDto> updateEmployee(@PathVariable Long id, @Valid @RequestBody EmployeeDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    public ResponseEntity<EmployeeStatisticsDto> getStatistics() {
        return ResponseEntity.ok(service.getStatistics());
    }

    @GetMapping("/search")
    public ResponseEntity<List<EmployeeDto>> searchEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String department) {
        
        List<EmployeeDto> employees;
        
        if (name != null && !name.trim().isEmpty() && role != null && !role.trim().isEmpty()) {
            employees = service.searchAndFilter(name.trim(), role.trim());
        } else if (name != null && !name.trim().isEmpty()) {
            employees = service.searchByName(name.trim());
        } else if (role != null && !role.trim().isEmpty()) {
            employees = service.filterByRole(role.trim());
        } else if (department != null && !department.trim().isEmpty()) {
            employees = service.findByDepartment(department.trim());
        } else {
            employees = service.getAll();
        }
        
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<List<EmployeeDto>> getEmployeesByDepartment(@PathVariable String department) {
        return ResponseEntity.ok(service.findByDepartment(department));
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<EmployeeDto>> getEmployeesByRole(@PathVariable String role) {
        return ResponseEntity.ok(service.filterByRole(role));
    }

    @PostMapping("/test")
    public ResponseEntity<String> testEndpoint(@RequestBody Map<String, Object> data) {
        System.out.println("Test endpoint received: " + data);
        return ResponseEntity.ok("Test endpoint working! Received: " + data);
    }
}