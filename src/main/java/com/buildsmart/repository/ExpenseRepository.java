package com.buildsmart.repository;

import com.buildsmart.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Integer> {
    
    @Query("SELECT e FROM Expense e WHERE e.projectId = :projectId ORDER BY e.expenseDate DESC")
    List<Expense> findByProjectIdOrderByExpenseDateDesc(@Param("projectId") Long projectId);
}
