package com.buildsmart.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Long id;
    
    @Column(name = "title", nullable = false, length = 255)
    private String title;
    
    @Column(name = "description", length = 4000)
    private String description;
    
    @Column(name = "report_type", nullable = false, length = 50)
    private String reportType; // USER_ACTIVITY, SYSTEM_USAGE, FINANCIAL_SUMMARY, etc.
    
    @Column(name = "status", length = 20)
    private String status = "DRAFT"; // DRAFT, GENERATED, ARCHIVED
    
    @Column(name = "generated_by")
    private Long generatedBy;
    
    @Column(name = "file_path", length = 500)
    private String filePath;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
}
