package com.buildsmart.strategy.impl;

import com.buildsmart.entity.Expense;
import com.buildsmart.strategy.ExpenseProcessingStrategy;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Strategy for processing OTHER expenses
 * Catch-all category for miscellaneous expenses that don't fit other categories
 */
@Component
public class OthersExpenseStrategy implements ExpenseProcessingStrategy {

    @Override
    public String getCategory() {
        return "OTHERS";
    }

    @Override
    public Expense process(Expense expense, MultipartFile receiptFile) {
        // Other expenses require detailed justification
        if (expense.getDescription() == null || expense.getDescription().trim().isEmpty()) {
            expense.setDescription("Other expense - requires detailed justification and approval");
        } else {
            expense.setDescription(expense.getDescription() + " [OTHER - Detailed Justification Required]");
        }
        
        return expense;
    }
}
