package com.buildsmart.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "deliveries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Delivery {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Item is required")
    @Column(nullable = false)
    private String item;
    
    @NotNull(message = "Quantity is required")
    @Column(name = "qty", nullable = false)
    private Integer quantity;
    
    @NotBlank(message = "Date is required")
    @Column(nullable = false)
    private String date;
    
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "Pending|In Transit|Delivered|Cancelled", 
             message = "Status must be one of: Pending, In Transit, Delivered, Cancelled")
    @Column(nullable = false)
    private String status;
    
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
}
