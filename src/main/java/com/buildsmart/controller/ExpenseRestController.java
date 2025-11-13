package com.buildsmart.controller;

import com.buildsmart.entity.Expense;
import com.buildsmart.entity.Project;
import com.buildsmart.service.ExpenseService;
import com.buildsmart.repository.ProjectRepository;
import com.buildsmart.repository.ExpenseRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/finance")
@CrossOrigin(origins = "*")
public class ExpenseRestController {

    private final ExpenseService expenseService;
    private final ProjectRepository projectRepository;
    private final ExpenseRepository expenseRepository;
    
    public ExpenseRestController(ExpenseService expenseService, ProjectRepository projectRepository, ExpenseRepository expenseRepository) {
        this.expenseService = expenseService;
        this.projectRepository = projectRepository;
        this.expenseRepository = expenseRepository;
    }

    @GetMapping("/expenses")
    public List<Expense> list(@RequestParam Long projectId) {
        return expenseService.listExpensesByProject(projectId);
    }

    @GetMapping("/expenses/paginated")
    public Map<String, Object> listPaginated(
            @RequestParam Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "expenseDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        return expenseService.listExpensesByProjectPaginated(projectId, page, size, sortBy, sortDirection);
    }

    @GetMapping("/expenses/{id}")
    public Expense get(@PathVariable Integer id) {
        return expenseService.getExpense(id);
    }

    @PostMapping("/expenses")
    public Expense create(
            @RequestParam Long projectId,
            @RequestParam String expenseDate, // e.g., 2024-09-15
            @RequestParam String expenseCategory,
            @RequestParam String expenseDescription,
            @RequestParam BigDecimal expenseAmount,
            @RequestParam(required=false) MultipartFile receiptFile,
            @RequestParam(required=false) String vendor
    ) {
        return expenseService.createExpense(projectId, LocalDate.parse(expenseDate), expenseCategory, expenseDescription, expenseAmount, receiptFile, vendor);
    }

    @PutMapping("/expenses/{id}")
    public Expense update(
            @PathVariable Integer id,
            @RequestParam String expenseDate,
            @RequestParam String expenseCategory,
            @RequestParam String expenseDescription,
            @RequestParam BigDecimal expenseAmount,
            @RequestParam(required=false) MultipartFile receiptFile,
            @RequestParam(required=false) String vendor
    ) {
        return expenseService.updateExpense(id, LocalDate.parse(expenseDate), expenseCategory, expenseDescription, expenseAmount, receiptFile, vendor);
    }

    @DeleteMapping("/expenses/{id}")
    public void delete(@PathVariable Integer id) {
        expenseService.deleteExpense(id);
    }

    @GetMapping("/test-simple")
    public String testSimple() {
        return "Simple test endpoint works!";
    }

    @GetMapping("/test-expenses")
    public String testExpenses() {
        try {
            List<Expense> expenses = expenseRepository.findAll();
            return "Found " + expenses.size() + " expenses in database";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @GetMapping("/projects")
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @GetMapping("/projects/{id}")
    public Project getProject(@PathVariable Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found: " + id));
    }

    @GetMapping("/projects/{id}/summary")
    public Map<String, Object> getProjectFinancialSummary(@PathVariable Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found: " + id));
        
        List<Expense> expenses = expenseService.listExpensesByProject(id);
        BigDecimal totalExpenses = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal remainingBalance = project.getTotalBudget().subtract(totalExpenses);
        double percentUsed = project.getTotalBudget().doubleValue() > 0 
                ? (totalExpenses.doubleValue() / project.getTotalBudget().doubleValue()) * 100 
                : 0;

        Map<String, Object> summary = new HashMap<>();
        summary.put("project", project);
        summary.put("totalBudget", project.getTotalBudget());
        summary.put("totalExpenses", totalExpenses);
        summary.put("remainingBalance", remainingBalance);
        summary.put("percentUsed", Math.round(percentUsed * 100.0) / 100.0);
        summary.put("expenseCount", expenses.size());
        
        return summary;
    }

    @GetMapping("/projects/{id}/expenses/categories")
    public Map<String, Object> getExpenseCategoriesSummary(@PathVariable Long id) {
        List<Expense> expenses = expenseService.listExpensesByProject(id);
        
        Map<String, BigDecimal> categoryTotals = new HashMap<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (Expense expense : expenses) {
            String category = expense.getCategory().toString();
            categoryTotals.merge(category, expense.getAmount(), BigDecimal::add);
            totalAmount = totalAmount.add(expense.getAmount());
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("categoryTotals", categoryTotals);
        result.put("totalAmount", totalAmount);
        
        // Calculate percentages
        Map<String, Double> categoryPercentages = new HashMap<>();
        for (Map.Entry<String, BigDecimal> entry : categoryTotals.entrySet()) {
            double percentage = totalAmount.doubleValue() > 0 
                    ? (entry.getValue().doubleValue() / totalAmount.doubleValue()) * 100 
                    : 0;
            categoryPercentages.put(entry.getKey(), Math.round(percentage * 100.0) / 100.0);
        }
        result.put("categoryPercentages", categoryPercentages);
        
        return result;
    }
}
