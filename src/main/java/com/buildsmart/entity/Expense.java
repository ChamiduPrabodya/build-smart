package com.buildsmart.entity;

import com.buildsmart.entity.enums.ExpenseCategory;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "expenses")
@Getter @Setter @NoArgsConstructor
public class Expense {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "expense_date")
    private LocalDate expenseDate;

    @Enumerated(EnumType.STRING)
    private ExpenseCategory category;

    @Column(name = "description", length = 4000)
    private String description;

    @Column(name = "amount", precision=18, scale=2)
    private BigDecimal amount;

    @Column(name = "receipt_path")
    private String receiptPath;

    @Column(name = "vendor")
    private String vendor;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
