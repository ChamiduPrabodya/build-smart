package com.buildsmart.controller;

import com.buildsmart.service.ExpenseService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
public class WebExpenseController {

    private final ExpenseService expenseService;

    public WebExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping("/logExpense")
    public String logExpense(
            @RequestParam("projectId") Long projectId,
            @RequestParam("expenseDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expenseDate,
            @RequestParam("expenseAmount") BigDecimal expenseAmount,
            @RequestParam("expenseCategory") String expenseCategory,
            @RequestParam("expenseDescription") String expenseDescription,
            @RequestParam(value="receiptFile", required=false) MultipartFile receiptFile,
            @RequestParam(value="vendor", required=false) String vendor
    ) {
        expenseService.createExpense(projectId, expenseDate, expenseCategory, expenseDescription, expenseAmount, receiptFile, vendor);
        // Redirect back to finance page (static)
        return "redirect:/finance.html";
    }
}
