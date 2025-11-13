package com.buildsmart.controller;

import com.buildsmart.entity.Delivery;
import com.buildsmart.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/deliveries")
@CrossOrigin(origins = "*")
public class DeliveryController {

    @Autowired
    private DeliveryRepository deliveryRepository;

    @GetMapping
    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Delivery> getDeliveryById(@PathVariable Long id) {
        Optional<Delivery> delivery = deliveryRepository.findById(id);
        return delivery.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public List<Delivery> getDeliveriesByStatus(@PathVariable String status) {
        return deliveryRepository.findByStatus(status);
    }

    @GetMapping("/project/{projectId}")
    public List<Delivery> getDeliveriesByProject(@PathVariable Long projectId) {
        return deliveryRepository.findByProjectId(projectId);
    }

    @GetMapping("/active")
    public List<Delivery> getActiveDeliveries() {
        return deliveryRepository.findActiveDeliveries();
    }

    @PostMapping
    public Delivery createDelivery(@Valid @RequestBody Delivery delivery) {
        return deliveryRepository.save(delivery);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Delivery> updateDelivery(@PathVariable Long id, @Valid @RequestBody Delivery deliveryDetails) {
        Optional<Delivery> optionalDelivery = deliveryRepository.findById(id);
        if (optionalDelivery.isPresent()) {
            Delivery delivery = optionalDelivery.get();
            delivery.setItem(deliveryDetails.getItem());
            delivery.setQuantity(deliveryDetails.getQuantity());
            delivery.setDate(deliveryDetails.getDate());
            delivery.setStatus(deliveryDetails.getStatus());
            delivery.setProjectId(deliveryDetails.getProjectId());
            return ResponseEntity.ok(deliveryRepository.save(delivery));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDelivery(@PathVariable Long id) {
        if (deliveryRepository.existsById(id)) {
            deliveryRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
