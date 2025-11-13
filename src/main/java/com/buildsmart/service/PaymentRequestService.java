package com.buildsmart.service;

import com.buildsmart.entity.PaymentRequest;
import com.buildsmart.entity.enums.ExpenseCategory;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRequestService {
    PaymentRequest create(Long projectId, BigDecimal amount, ExpenseCategory category, String description, String requestedBy, String notes);
    List<PaymentRequest> listByProject(Long projectId);
    PaymentRequest get(Integer id);
    void delete(Integer id);
    PaymentRequest updatePaymentRequest(PaymentRequest paymentRequest);
}


