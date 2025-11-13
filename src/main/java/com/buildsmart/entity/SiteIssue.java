package com.buildsmart.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "site_issues")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class SiteIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;

    @Column(length = 20)
    private String severity; // LOW, MEDIUM, HIGH, CRITICAL

    @Column(length = 20)
    @Builder.Default
    private String status = "OPEN"; // OPEN, IN_PROGRESS, RESOLVED, CLOSED

    @Column(length = 50)
    private String category; // SAFETY, MATERIAL, EQUIPMENT, PERSONNEL, QUALITY

    @Column(length = 255)
    private String reportedBy;

    @Column(length = 255)
    private String assignedTo;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String resolution;

    @Column(length = 500)
    private String photos; // Comma-separated file paths

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @JsonIgnore
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    @JsonIgnore
    private Employee employee;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper methods
    public String getProjectName() {
        return project != null ? project.getName() : null;
    }

    public String getEmployeeName() {
        return employee != null ? employee.getFullName() : null;
    }

    public String getEmployeeId() {
        return employee != null ? employee.getEmployeeId() : null;
    }
}
