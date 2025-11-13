package com.buildsmart.controller;

import com.buildsmart.entity.PaymentRequest;
import com.buildsmart.entity.enums.ExpenseCategory;
import com.buildsmart.service.PaymentRequestService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/finance")
@CrossOrigin(origins = "*")
public class PaymentRequestRestController {

    private final PaymentRequestService paymentRequestService;

    public PaymentRequestRestController(PaymentRequestService paymentRequestService) {
        this.paymentRequestService = paymentRequestService;
    }

    @PostMapping("/payments")
    public PaymentRequest create(
            @RequestParam Long projectId,
            @RequestParam BigDecimal amount,
            @RequestParam String category,
            @RequestParam String description,
            @RequestParam(required = false) String requestedBy,
            @RequestParam(required = false) String notes
    ) {
        return paymentRequestService.create(
                projectId,
                amount,
                ExpenseCategory.valueOf(category.toUpperCase()),
                description,
                requestedBy,
                notes
        );
    }

    @GetMapping("/payments")
    public List<PaymentRequest> list(@RequestParam Long projectId) {
        return paymentRequestService.listByProject(projectId);
    }

    @GetMapping("/payments/{id}")
    public PaymentRequest get(@PathVariable Integer id) {
        return paymentRequestService.get(id);
    }

    @DeleteMapping("/payments/{id}")
    public void delete(@PathVariable Integer id) {
        paymentRequestService.delete(id);
    }
}


