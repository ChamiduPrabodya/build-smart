package com.buildsmart.strategy.impl;

import com.buildsmart.entity.Expense;
import com.buildsmart.strategy.ExpenseProcessingStrategy;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Strategy for processing MATERIALS expenses (plural form)
 * Similar to Material but with bulk purchase considerations
 */
@Component
public class MaterialsExpenseStrategy implements ExpenseProcessingStrategy {

    @Override
    public String getCategory() {
        return "MATERIALS";
    }

    @Override
    public Expense process(Expense expense, MultipartFile receiptFile) {
        // Materials expenses should have vendor information and bulk pricing
        if (expense.getVendor() == null || expense.getVendor().trim().isEmpty()) {
            expense.setVendor("Materials Supplier - Bulk Pricing Verification Required");
        }
        
        // Add materials-specific processing notes
        if (expense.getDescription() == null || expense.getDescription().trim().isEmpty()) {
            expense.setDescription("Materials purchase - requires bulk quantity and specification validation");
        } else {
            expense.setDescription(expense.getDescription() + " [MATERIALS - Bulk Quantity Verification Required]");
        }
        
        return expense;
    }
}
