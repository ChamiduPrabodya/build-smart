package com.buildsmart.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "safety")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Safety {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Type is required")
    @Pattern(regexp = "Inspection|Incident|Training|Audit", 
             message = "Type must be one of: Inspection, Incident, Training, Audit")
    @Column(nullable = false)
    private String type;
    
    @NotBlank(message = "Description is required")
    @Column(nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String description;
    
    @NotBlank(message = "Date is required")
    @Column(nullable = false)
    private String date;
    
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "Open|In Progress|Closed|Resolved", 
             message = "Status must be one of: Open, In Progress, Closed, Resolved")
    @Column(nullable = false)
    private String status;
    
    // Foreign key relationship to Employee entity
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;
    
    @Column(name = "project_id")
    private Long projectId;
    
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }
    
    // Helper method to get employee ID string for display purposes
    public String getEmployeeIdString() {
        return employee != null ? employee.getEmployeeId() : null;
    }
    
    // Helper method to get employee name for display purposes
    public String getEmployeeName() {
        return employee != null ? employee.getFullName() : null;
    }
}
