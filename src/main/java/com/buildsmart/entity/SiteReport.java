package com.buildsmart.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "site_reports")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class SiteReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate reportDate;

    @Column(nullable = false, length = 255)
    private String author;

    @Column(nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String summary;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String detailedReport;

    @Column(length = 50)
    @Builder.Default
    private String status = "DRAFT"; // DRAFT, SUBMITTED, REVIEWED, APPROVED

    @Column(length = 500)
    private String photos; // Comma-separated file paths

    @Column(length = 500)
    private String attachments; // Comma-separated file paths

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    @JsonIgnore
    private Project project;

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

    // Helper method to get project name
    public String getProjectName() {
        return project != null ? project.getName() : null;
    }
}
