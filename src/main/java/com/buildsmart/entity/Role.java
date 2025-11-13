package com.buildsmart.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles")
@Data @NoArgsConstructor @AllArgsConstructor
public class Role {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Long id;
    
    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name; // e.g. ROLE_ADMIN, ROLE_PM
    
    @Column(name = "description", length = 255)
    private String description;
}
