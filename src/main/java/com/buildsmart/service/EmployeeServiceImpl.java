package com.buildsmart.service;

import com.buildsmart.dto.EmployeeDto;
import com.buildsmart.dto.EmployeeStatisticsDto;
import com.buildsmart.entity.Employee;
import com.buildsmart.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;

    private Employee mapToEntity(EmployeeDto dto) {
        Employee employee = new Employee();
        employee.setId(dto.getId());
        employee.setFullName(dto.getFullName());
        employee.setEmployeeId(dto.getEmployeeId());
        employee.setNicNumber(dto.getNicNumber());
        employee.setPhoneNumber(dto.getPhoneNumber());
        employee.setEmail(dto.getEmail());
        employee.setAddress(dto.getAddress());
        employee.setHireDate(dto.getHireDate());
        employee.setJobRole(dto.getJobRole());
        employee.setDepartment(dto.getDepartment());
        employee.setEmergencyContact(dto.getEmergencyContact());
        employee.setSalary(dto.getSalary());
        employee.setNotes(dto.getNotes());
        employee.setStatus(dto.getStatus());
        return employee;
    }

    private EmployeeDto mapToDto(Employee entity) {
        return EmployeeDto.builder()
                .id(entity.getId())
                .fullName(entity.getFullName())
                .employeeId(entity.getEmployeeId())
                .nicNumber(entity.getNicNumber())
                .phoneNumber(entity.getPhoneNumber())
                .email(entity.getEmail())
                .address(entity.getAddress())
                .hireDate(entity.getHireDate())
                .jobRole(entity.getJobRole())
                .department(entity.getDepartment())
                .emergencyContact(entity.getEmergencyContact())
                .salary(entity.getSalary())
                .notes(entity.getNotes())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    @Override
    public EmployeeDto create(EmployeeDto dto) {
        try {
            // Set default status if not provided
            if (dto.getStatus() == null || dto.getStatus().trim().isEmpty()) {
                dto.setStatus("Active");
            }
            
            // Generate employee ID if not provided
            if (dto.getEmployeeId() == null || dto.getEmployeeId().trim().isEmpty()) {
                dto.setEmployeeId(generateEmployeeId());
            }
            
            // Check if employee ID already exists
            if (repository.findByEmployeeId(dto.getEmployeeId()) != null) {
                throw new RuntimeException("Employee ID already exists: " + dto.getEmployeeId());
            }
            
            // Check if NIC number already exists
            if (repository.findByNicNumber(dto.getNicNumber()) != null) {
                throw new RuntimeException("NIC number already exists: " + dto.getNicNumber());
            }
            
            Employee saved = repository.save(mapToEntity(dto));
            return mapToDto(saved);
        } catch (Exception e) {
            System.err.println("Error in create method: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    private String generateEmployeeId() {
        // Generate a simple employee ID
        long count = repository.count();
        return String.format("EMP%03d", count + 1);
    }

    @Override
    public List<EmployeeDto> getAll() {
        return repository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeDto getById(Long id) {
        return repository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + id));
    }

    @Override
    public EmployeeDto update(Long id, EmployeeDto dto) {
        Employee existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + id));

        existing.setFullName(dto.getFullName());
        existing.setEmployeeId(dto.getEmployeeId());
        existing.setNicNumber(dto.getNicNumber());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setEmail(dto.getEmail());
        existing.setAddress(dto.getAddress());
        existing.setHireDate(dto.getHireDate());
        existing.setJobRole(dto.getJobRole());
        existing.setDepartment(dto.getDepartment());
        existing.setEmergencyContact(dto.getEmergencyContact());
        existing.setSalary(dto.getSalary());
        existing.setNotes(dto.getNotes());
        existing.setStatus(dto.getStatus());

        Employee updated = repository.save(existing);
        return mapToDto(updated);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public EmployeeStatisticsDto getStatistics() {
        long totalEmployees = repository.count();
        long activeEmployees = repository.findByStatus("Active").size();
        long newThisMonth = repository.countEmployeesHiredThisMonth();
        long totalJobRoles = repository.countDistinctJobRoles();

        return EmployeeStatisticsDto.builder()
                .totalEmployees(totalEmployees)
                .activeEmployees(activeEmployees)
                .newThisMonth(newThisMonth)
                .totalJobRoles(totalJobRoles)
                .build();
    }

    @Override
    public List<EmployeeDto> searchByName(String name) {
        return repository.findByFullNameContainingIgnoreCase(name).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeDto> filterByRole(String jobRole) {
        return repository.findByJobRole(jobRole).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeDto> searchAndFilter(String name, String jobRole) {
        return repository.findByFullNameContainingIgnoreCaseAndJobRole(name, jobRole).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeDto> findByDepartment(String department) {
        return repository.findByDepartment(department).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeDto getByEmployeeId(String employeeId) {
        Employee employee = repository.findByEmployeeId(employeeId);
        if (employee == null) {
            throw new RuntimeException("Employee not found with Employee ID: " + employeeId);
        }
        return mapToDto(employee);
    }
}
