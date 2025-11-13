package com.buildsmart.strategy;

import com.buildsmart.entity.Expense;
import org.springframework.web.multipart.MultipartFile;

/**
 * Strategy interface for processing different types of expenses
 * Each expense category can have its own processing logic
 */
public interface ExpenseProcessingStrategy {
    
    /**
     * Return the expense category this strategy handles
     */
    String getCategory();
    
    /**
     * Process the expense with category-specific logic
     * @param expense The expense to process
     * @param receiptFile Optional receipt file
     * @return Processed expense with any additional processing
     */
    Expense process(Expense expense, MultipartFile receiptFile);
}
