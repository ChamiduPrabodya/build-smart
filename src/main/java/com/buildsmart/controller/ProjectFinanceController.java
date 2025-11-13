package com.buildsmart.controller;

import com.buildsmart.entity.Expense;
import com.buildsmart.entity.PaymentRequest;
import com.buildsmart.entity.Project;
import com.buildsmart.entity.enums.PaymentStatus;
import com.buildsmart.service.ExpenseService;
import com.buildsmart.service.PaymentRequestService;
import com.buildsmart.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin
public class ProjectFinanceController {

    private final ProjectService projectService;
    private final ExpenseService expenseService;
    private final PaymentRequestService paymentRequestService;

    public ProjectFinanceController(ProjectService projectService, 
                                   ExpenseService expenseService,
                                   PaymentRequestService paymentRequestService) {
        this.projectService = projectService;
        this.expenseService = expenseService;
        this.paymentRequestService = paymentRequestService;
    }

    @GetMapping("/{projectId}/financial-summary")
    public Map<String, Object> getProjectFinancialSummary(@PathVariable Long projectId) {
        Project project = projectService.getById(projectId);
        List<Expense> expenses = expenseService.listExpensesByProject(projectId);
        List<PaymentRequest> paymentRequests = paymentRequestService.listByProject(projectId);

        // Calculate totals
        BigDecimal totalExpenses = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaymentRequests = paymentRequests.stream()
                .map(PaymentRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pendingPayments = paymentRequests.stream()
                .filter(pr -> pr.getStatus() == PaymentStatus.PENDING)
                .map(PaymentRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal approvedPayments = paymentRequests.stream()
                .filter(pr -> pr.getStatus() == PaymentStatus.APPROVED)
                .map(PaymentRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal budget = project.getTotalBudget() != null ? project.getTotalBudget() : 
                           (project.getBudget() != null ? project.getBudget() : BigDecimal.ZERO);
        
        BigDecimal remainingBudget = budget.subtract(totalExpenses);
        
        double budgetUsedPercentage = budget.compareTo(BigDecimal.ZERO) > 0 ? 
                totalExpenses.divide(budget, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal(100)).doubleValue() : 0.0;

        // Expense breakdown by category
        Map<String, BigDecimal> expensesByCategory = new HashMap<>();
        expenses.forEach(expense -> {
            String category = expense.getCategory().toString();
            expensesByCategory.merge(category, expense.getAmount(), BigDecimal::add);
        });

        Map<String, Object> summary = new HashMap<>();
        summary.put("projectId", projectId);
        summary.put("projectName", project.getName());
        summary.put("totalBudget", budget);
        summary.put("totalExpenses", totalExpenses);
        summary.put("remainingBudget", remainingBudget);
        summary.put("budgetUsedPercentage", Math.round(budgetUsedPercentage * 100.0) / 100.0);
        summary.put("totalPaymentRequests", totalPaymentRequests);
        summary.put("pendingPayments", pendingPayments);
        summary.put("approvedPayments", approvedPayments);
        summary.put("expensesByCategory", expensesByCategory);
        summary.put("expenseCount", expenses.size());
        summary.put("paymentRequestCount", paymentRequests.size());

        return summary;
    }

    @GetMapping("/{projectId}/recent-expenses")
    public List<Expense> getRecentExpenses(@PathVariable Long projectId, 
                                          @RequestParam(defaultValue = "5") int limit) {
        List<Expense> allExpenses = expenseService.listExpensesByProject(projectId);
        return allExpenses.stream()
                .limit(limit)
                .toList();
    }

    @GetMapping("/{projectId}/payment-requests")
    public List<PaymentRequest> getProjectPaymentRequests(@PathVariable Long projectId) {
        return paymentRequestService.listByProject(projectId);
    }

    @PutMapping("/payment-requests/{paymentRequestId}/approve")
    public ResponseEntity<PaymentRequest> approvePaymentRequest(@PathVariable Integer paymentRequestId,
                                                               @RequestParam String approvedBy) {
        PaymentRequest paymentRequest = paymentRequestService.get(paymentRequestId);
        
        // Update status and add approval info
        paymentRequest.setStatus(PaymentStatus.APPROVED);
        paymentRequest.setNotes(paymentRequest.getNotes() + 
                "\n[APPROVED by " + approvedBy + " on " + java.time.LocalDate.now() + "]");
        
        // Save the updated payment request
        PaymentRequest updated = paymentRequestService.updatePaymentRequest(paymentRequest);
        
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/payment-requests/{paymentRequestId}/reject")
    public ResponseEntity<PaymentRequest> rejectPaymentRequest(@PathVariable Integer paymentRequestId,
                                                              @RequestParam String rejectedBy,
                                                              @RequestParam(required = false) String reason) {
        PaymentRequest paymentRequest = paymentRequestService.get(paymentRequestId);
        
        // Update status and add rejection info
        paymentRequest.setStatus(PaymentStatus.REJECTED);
        String rejectionNote = "\n[REJECTED by " + rejectedBy + " on " + java.time.LocalDate.now() + "]";
        if (reason != null && !reason.trim().isEmpty()) {
            rejectionNote += "\nReason: " + reason;
        }
        paymentRequest.setNotes(paymentRequest.getNotes() + rejectionNote);
        
        // Save the updated payment request
        PaymentRequest updated = paymentRequestService.updatePaymentRequest(paymentRequest);
        
        return ResponseEntity.ok(updated);
    }
}
