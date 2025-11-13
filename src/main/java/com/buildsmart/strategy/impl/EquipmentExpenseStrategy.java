package com.buildsmart.strategy.impl;

import com.buildsmart.entity.Expense;
import com.buildsmart.strategy.ExpenseProcessingStrategy;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Strategy for processing EQUIPMENT expenses
 * Equipment expenses require maintenance records and depreciation calculations
 */
@Component
public class EquipmentExpenseStrategy implements ExpenseProcessingStrategy {

    @Override
    public String getCategory() {
        return "EQUIPMENT";
    }

    @Override
    public Expense process(Expense expense, MultipartFile receiptFile) {
        // Equipment expenses should have detailed descriptions for asset tracking
        if (expense.getDescription() == null || expense.getDescription().trim().isEmpty()) {
            expense.setDescription("Equipment expense - requires asset registration and maintenance schedule");
        } else {
            expense.setDescription(expense.getDescription() + " [EQUIPMENT - Asset Registration Required]");
        }
        
        // Equipment purchases often require warranty information
        if (expense.getVendor() == null || expense.getVendor().trim().isEmpty()) {
            expense.setVendor("Equipment Vendor - Warranty Information Required");
        }
        
        return expense;
    }
}
