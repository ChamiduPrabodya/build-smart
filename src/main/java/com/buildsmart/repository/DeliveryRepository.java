package com.buildsmart.repository;

import com.buildsmart.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    
    List<Delivery> findByStatus(String status);
    
    List<Delivery> findByProjectId(Long projectId);
    
    @Query("SELECT d FROM Delivery d WHERE d.status != 'Delivered'")
    List<Delivery> findActiveDeliveries();
    
    @Query("SELECT d FROM Delivery d WHERE d.date = :date")
    List<Delivery> findByDate(@Param("date") String date);
}
