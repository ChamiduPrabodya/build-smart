package com.buildsmart.repository;

import com.buildsmart.entity.PaymentRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, Integer> {

    @Query("SELECT p FROM PaymentRequest p WHERE p.projectId = :projectId ORDER BY p.requestDate DESC, p.id DESC")
    List<PaymentRequest> findByProjectId(@Param("projectId") Long projectId);
}


