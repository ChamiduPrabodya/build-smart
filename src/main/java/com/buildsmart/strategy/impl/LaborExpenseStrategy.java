package com.buildsmart.strategy.impl;

import com.buildsmart.entity.Expense;
import com.buildsmart.strategy.ExpenseProcessingStrategy;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Strategy for processing LABOR expenses
 * Labor expenses typically require timesheet validation and hourly rate verification
 */
@Component
public class LaborExpenseStrategy implements ExpenseProcessingStrategy {

    @Override
    public String getCategory() {
        return "LABOR";
    }

    @Override
    public Expense process(Expense expense, MultipartFile receiptFile) {
        // For labor expenses, we might want to add specific processing logic
        // such as calculating overtime, validating hours, etc.
        
        // Add labor-specific notes to description
        if (expense.getDescription() == null || expense.getDescription().trim().isEmpty()) {
            expense.setDescription("Labor expense - requires timesheet validation");
        } else {
            expense.setDescription(expense.getDescription() + " [LABOR - Timesheet Required]");
        }
        
        return expense;
    }
}
