package com.buildsmart.strategy.impl;

import com.buildsmart.entity.Expense;
import com.buildsmart.strategy.ExpenseProcessingStrategy;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Strategy for processing OVERHEADS expenses
 * Overhead expenses include utilities, office supplies, administrative costs
 */
@Component
public class OverheadExpenseStrategy implements ExpenseProcessingStrategy {

    @Override
    public String getCategory() {
        return "OVERHEADS";
    }

    @Override
    public Expense process(Expense expense, MultipartFile receiptFile) {
        // Overhead expenses should be categorized for accounting purposes
        if (expense.getDescription() == null || expense.getDescription().trim().isEmpty()) {
            expense.setDescription("Overhead expense - requires accounting categorization");
        } else {
            expense.setDescription(expense.getDescription() + " [OVERHEAD - Accounting Category Required]");
        }
        
        return expense;
    }
}
