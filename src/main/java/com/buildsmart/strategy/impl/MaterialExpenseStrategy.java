package com.buildsmart.strategy.impl;

import com.buildsmart.entity.Expense;
import com.buildsmart.strategy.ExpenseProcessingStrategy;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Strategy for processing MATERIAL/MATERIALS expenses
 * Material expenses require vendor information and quantity validation
 */
@Component
public class MaterialExpenseStrategy implements ExpenseProcessingStrategy {

    @Override
    public String getCategory() {
        return "MATERIAL";
    }

    @Override
    public Expense process(Expense expense, MultipartFile receiptFile) {
        // Material expenses should have vendor information
        if (expense.getVendor() == null || expense.getVendor().trim().isEmpty()) {
            expense.setVendor("Unknown Vendor - Verification Required");
        }
        
        // Add material-specific processing notes
        if (expense.getDescription() == null || expense.getDescription().trim().isEmpty()) {
            expense.setDescription("Material purchase - requires quantity and specification validation");
        } else {
            expense.setDescription(expense.getDescription() + " [MATERIAL - Quantity Verification Required]");
        }
        
        return expense;
    }
}
