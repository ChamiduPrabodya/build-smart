package com.buildsmart.service;

import com.buildsmart.entity.Expense;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ExpenseService {
    Expense createExpense(Long projectId, LocalDate date, String category,
                          String description, BigDecimal amount, MultipartFile receiptFile, String vendor);
    List<Expense> listExpensesByProject(Long projectId);
    Map<String, Object> listExpensesByProjectPaginated(Long projectId, int page, int size, String sortBy, String sortDirection);
    Expense getExpense(Integer id);
    Expense updateExpense(Integer id, LocalDate date, String category, String description, BigDecimal amount, MultipartFile receiptFile, String vendor);
    void deleteExpense(Integer id); // soft delete
}
