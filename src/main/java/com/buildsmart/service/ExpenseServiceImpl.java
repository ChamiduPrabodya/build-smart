package com.buildsmart.service;

import com.buildsmart.entity.Expense;
import com.buildsmart.entity.enums.ExpenseCategory;
import com.buildsmart.repository.ExpenseRepository;
import com.buildsmart.repository.ProjectRepository;
import com.buildsmart.strategy.ExpenseProcessingStrategy;
import com.buildsmart.strategy.ExpenseStrategyFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ProjectRepository projectRepository;
    private final FileStorageService fileStorageService;
    private final ExpenseStrategyFactory strategyFactory;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository, ProjectRepository projectRepository,
                              FileStorageService fileStorageService, ExpenseStrategyFactory strategyFactory) {
        this.expenseRepository = expenseRepository;
        this.projectRepository = projectRepository;
        this.fileStorageService = fileStorageService;
        this.strategyFactory = strategyFactory;
    }

    @Override
    public Expense createExpense(Long projectId, LocalDate date, String category, String description,
                                 BigDecimal amount, MultipartFile receiptFile, String vendor) {

        // Verify project exists
        projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));

        Expense e = new Expense();
        e.setProjectId(projectId);
        e.setExpenseDate(date);
        e.setCategory(ExpenseCategory.valueOf(category.toUpperCase()));
        e.setDescription(description);
        e.setAmount(amount);
        e.setVendor(vendor);

        // Apply strategy pattern for category-specific processing
        ExpenseProcessingStrategy strategy = strategyFactory.getStrategy(category.toUpperCase());
        if (strategy != null) {
            // Process using strategy-specific logic
            e = strategy.process(e, receiptFile);
        }

        String stored = fileStorageService.storeFile(receiptFile);
        if (stored != null) e.setReceiptPath(stored);

        return expenseRepository.save(e);
    }

    @Override
    public List<Expense> listExpensesByProject(Long projectId) {
        return expenseRepository.findByProjectIdOrderByExpenseDateDesc(projectId);
    }

    @Override
    public Map<String, Object> listExpensesByProjectPaginated(Long projectId, int page, int size, String sortBy, String sortDirection) {
        List<Expense> allExpenses = expenseRepository.findByProjectIdOrderByExpenseDateDesc(projectId);
        
        // Apply sorting algorithm
        allExpenses = sortExpenses(allExpenses, sortBy, sortDirection);
        
        int totalExpenses = allExpenses.size();
        int totalPages = (int) Math.ceil((double) totalExpenses / size);
        int startIndex = page * size;
        int endIndex = Math.min(startIndex + size, totalExpenses);
        
        List<Expense> pageExpenses = allExpenses.subList(startIndex, endIndex);
        
        Map<String, Object> result = new HashMap<>();
        result.put("expenses", pageExpenses);
        result.put("currentPage", page);
        result.put("totalPages", totalPages);
        result.put("totalExpenses", totalExpenses);
        result.put("pageSize", size);
        result.put("hasNext", page < totalPages - 1);
        result.put("hasPrevious", page > 0);
        result.put("sortBy", sortBy);
        result.put("sortDirection", sortDirection);
        
        return result;
    }

    private List<Expense> sortExpenses(List<Expense> expenses, String sortBy, String sortDirection) {
        return expenses.stream()
                .sorted((e1, e2) -> {
                    int comparison = 0;
                    
                    switch (sortBy.toLowerCase()) {
                        case "expensedate":
                            comparison = e1.getExpenseDate().compareTo(e2.getExpenseDate());
                            break;
                        case "category":
                            comparison = e1.getCategory().toString().compareTo(e2.getCategory().toString());
                            break;
                        case "description":
                            comparison = e1.getDescription().compareToIgnoreCase(e2.getDescription());
                            break;
                        case "amount":
                            comparison = e1.getAmount().compareTo(e2.getAmount());
                            break;
                        default:
                            comparison = e1.getExpenseDate().compareTo(e2.getExpenseDate());
                    }
                    
                    return "desc".equalsIgnoreCase(sortDirection) ? -comparison : comparison;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public Expense getExpense(Integer id) {
        return expenseRepository.findById(id).orElseThrow(() -> new RuntimeException("Expense not found"));
    }

    @Override
    public Expense updateExpense(Integer id, LocalDate date, String category, String description, BigDecimal amount, MultipartFile receiptFile, String vendor) {
        Expense e = getExpense(id);
        e.setExpenseDate(date);
        e.setCategory(ExpenseCategory.valueOf(category.toUpperCase()));
        e.setDescription(description);
        e.setAmount(amount);
        e.setVendor(vendor);
        
        // Apply strategy pattern for category-specific processing
        ExpenseProcessingStrategy strategy = strategyFactory.getStrategy(category.toUpperCase());
        if (strategy != null) {
            // Process using strategy-specific logic
            e = strategy.process(e, receiptFile);
        }
        
        if (receiptFile != null && !receiptFile.isEmpty()) {
            String stored = fileStorageService.storeFile(receiptFile);
            e.setReceiptPath(stored);
        }
        return expenseRepository.save(e);
    }

    @Override
    public void deleteExpense(Integer id) {
        // Hard delete - completely remove the expense from database
        expenseRepository.deleteById(id);
    }
}
