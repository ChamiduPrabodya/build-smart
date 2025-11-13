package com.buildsmart.repository;

import com.buildsmart.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    // Find employee by employee ID
    Employee findByEmployeeId(String employeeId);
    
    // Find employee by NIC number
    Employee findByNicNumber(String nicNumber);
    
    // Find employees by status
    List<Employee> findByStatus(String status);
    
    // Find employees by job role
    List<Employee> findByJobRole(String jobRole);
    
    // Find employees by department
    List<Employee> findByDepartment(String department);
    
    // Count employees hired in the current month
    @Query("SELECT COUNT(e) FROM Employee e WHERE YEAR(e.hireDate) = YEAR(CURRENT_DATE) AND MONTH(e.hireDate) = MONTH(CURRENT_DATE)")
    long countEmployeesHiredThisMonth();
    
    // Count distinct job roles
    @Query("SELECT COUNT(DISTINCT e.jobRole) FROM Employee e")
    long countDistinctJobRoles();
    
    // Search employees by name (case-insensitive)
    @Query("SELECT e FROM Employee e WHERE LOWER(e.fullName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Employee> findByFullNameContainingIgnoreCase(@Param("name") String name);
    
    // Search by name and filter by role combined
    @Query("SELECT e FROM Employee e WHERE LOWER(e.fullName) LIKE LOWER(CONCAT('%', :name, '%')) AND e.jobRole = :jobRole")
    List<Employee> findByFullNameContainingIgnoreCaseAndJobRole(@Param("name") String name, @Param("jobRole") String jobRole);
    
    // Find employees by job role and department
    @Query("SELECT e FROM Employee e WHERE e.jobRole = :jobRole AND e.department = :department")
    List<Employee> findByJobRoleAndDepartment(@Param("jobRole") String jobRole, @Param("department") String department);
}