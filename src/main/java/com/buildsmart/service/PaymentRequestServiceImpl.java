package com.buildsmart.service;

import com.buildsmart.entity.PaymentRequest;
import com.buildsmart.entity.Project;
import com.buildsmart.entity.enums.ExpenseCategory;
import com.buildsmart.entity.enums.PaymentStatus;
import com.buildsmart.repository.PaymentRequestRepository;
import com.buildsmart.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentRequestServiceImpl implements PaymentRequestService {

    private final PaymentRequestRepository paymentRequestRepository;
    private final ProjectRepository projectRepository;

    public PaymentRequestServiceImpl(PaymentRequestRepository paymentRequestRepository, ProjectRepository projectRepository) {
        this.paymentRequestRepository = paymentRequestRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    @Transactional
    public PaymentRequest create(Long projectId, BigDecimal amount, ExpenseCategory category, String description, String requestedBy, String notes) {
        // Validate project exists
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));

        PaymentRequest pr = new PaymentRequest();
        pr.setProjectId(project.getId());
        pr.setAmount(amount);
        pr.setRequestedBy(requestedBy);
        pr.setCategory(category);
        pr.setDescription(description);
        pr.setNotes(notes);
        // status defaults to PENDING via entity

        return paymentRequestRepository.save(pr);
    }

    @Override
    public List<PaymentRequest> listByProject(Long projectId) {
        return paymentRequestRepository.findByProjectId(projectId);
    }

    @Override
    public PaymentRequest get(Integer id) {
        return paymentRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PaymentRequest not found: " + id));
    }

    @Override
    public void delete(Integer id) {
        PaymentRequest paymentRequest = paymentRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PaymentRequest not found: " + id));
        
        // Prevent deletion of approved or rejected payment requests
        if (paymentRequest.getStatus() == PaymentStatus.APPROVED || 
            paymentRequest.getStatus() == PaymentStatus.REJECTED) {
            throw new RuntimeException("Cannot delete payment request with status: " + paymentRequest.getStatus() + 
                    ". Only PENDING payment requests can be deleted.");
        }
        
        paymentRequestRepository.deleteById(id);
    }

    @Override
    public PaymentRequest updatePaymentRequest(PaymentRequest paymentRequest) {
        return paymentRequestRepository.save(paymentRequest);
    }
}


