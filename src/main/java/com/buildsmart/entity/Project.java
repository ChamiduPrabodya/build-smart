package com.buildsmart.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects", schema = "dbo")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Column(nullable = false, length = 255)
    private String name;

    private String location;

    private LocalDate startDate;
    private LocalDate endDate;

    @Positive(message = "Budget must be positive")
    @Column(name = "total_budget", precision = 18, scale = 2)
    private BigDecimal budget;

    @Pattern(
            regexp = "PLANNING|ACTIVE|COMPLETED",
            message = "Status must be PLANNING, ACTIVE, or COMPLETED"
    )

    @Column(length = 30)
    private String status; // PLANNING, ACTIVE, COMPLETED

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;


    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    @JsonIgnore
    private List<Task> tasks = new ArrayList<>();

    // cross-field: endDate must be after startDate
    @AssertTrue(message = "End date must be after start date")
    public boolean isDateRangeValid() {
        if (startDate == null || endDate == null) return true;   // let nulls pass
        return endDate.isAfter(startDate);
    }

    public void setTotalBudget(BigDecimal projectBudget) {
        this.budget = projectBudget;
    }

    public BigDecimal getTotalBudget() {
        return this.budget != null ? this.budget : BigDecimal.ZERO;
    }
}

