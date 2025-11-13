package com.buildsmart.repository;

import com.buildsmart.entity.Safety;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SafetyRepository extends JpaRepository<Safety, Long> {
    
    List<Safety> findByType(String type);
    
    List<Safety> findByStatus(String status);
    
    List<Safety> findByProjectId(Long projectId);
    
    // Find by employee ID (using the Employee entity relationship)
    @Query("SELECT s FROM Safety s WHERE s.employee.id = :employeeId")
    List<Safety> findByEmployeeId(@Param("employeeId") Long employeeId);
    
    // Find by employee ID string (using the Employee entity relationship)
    @Query("SELECT s FROM Safety s WHERE s.employee.employeeId = :employeeIdString")
    List<Safety> findByEmployeeIdString(@Param("employeeIdString") String employeeIdString);
    
    @Query("SELECT s FROM Safety s WHERE s.createdAt >= :thirtyDaysAgo")
    List<Safety> findRecentSafetyRecords(@Param("thirtyDaysAgo") java.time.LocalDateTime thirtyDaysAgo);
    
    @Query("SELECT s FROM Safety s WHERE s.type = :type AND s.status = :status")
    List<Safety> findByTypeAndStatus(@Param("type") String type, @Param("status") String status);
    
    // Find all safety records with employee information (for admin display)
    @Query("SELECT s FROM Safety s LEFT JOIN FETCH s.employee ORDER BY s.createdAt DESC")
    List<Safety> findAllWithEmployeeInfo();
}
