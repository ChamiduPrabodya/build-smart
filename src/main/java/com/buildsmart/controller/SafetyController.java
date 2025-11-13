package com.buildsmart.controller;

import com.buildsmart.entity.Safety;
import com.buildsmart.repository.SafetyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/safety")
@CrossOrigin(origins = "*")
public class SafetyController {

    @Autowired
    private SafetyRepository safetyRepository;

    @GetMapping
    public List<Safety> getAllSafetyRecords() {
        return safetyRepository.findAllWithEmployeeInfo();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Safety> getSafetyById(@PathVariable Long id) {
        Optional<Safety> safety = safetyRepository.findById(id);
        return safety.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/type/{type}")
    public List<Safety> getSafetyByType(@PathVariable String type) {
        return safetyRepository.findByType(type);
    }

    @GetMapping("/status/{status}")
    public List<Safety> getSafetyByStatus(@PathVariable String status) {
        return safetyRepository.findByStatus(status);
    }

    @GetMapping("/project/{projectId}")
    public List<Safety> getSafetyByProject(@PathVariable Long projectId) {
        return safetyRepository.findByProjectId(projectId);
    }

    @GetMapping("/employee/{employeeId}")
    public List<Safety> getSafetyByEmployee(@PathVariable Long employeeId) {
        return safetyRepository.findByEmployeeId(employeeId);
    }

    @GetMapping("/employee-string/{employeeIdString}")
    public List<Safety> getSafetyByEmployeeString(@PathVariable String employeeIdString) {
        return safetyRepository.findByEmployeeIdString(employeeIdString);
    }

    @GetMapping("/recent")
    public List<Safety> getRecentSafetyRecords() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        return safetyRepository.findRecentSafetyRecords(thirtyDaysAgo);
    }

    @GetMapping("/filter")
    public List<Safety> getSafetyByTypeAndStatus(@RequestParam String type, @RequestParam String status) {
        return safetyRepository.findByTypeAndStatus(type, status);
    }

    @PostMapping
    public Safety createSafety(@Valid @RequestBody Safety safety) {
        return safetyRepository.save(safety);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Safety> updateSafety(@PathVariable Long id, @Valid @RequestBody Safety safetyDetails) {
        Optional<Safety> optionalSafety = safetyRepository.findById(id);
        if (optionalSafety.isPresent()) {
            Safety safety = optionalSafety.get();
            safety.setType(safetyDetails.getType());
            safety.setDescription(safetyDetails.getDescription());
            safety.setDate(safetyDetails.getDate());
            safety.setStatus(safetyDetails.getStatus());
            safety.setEmployee(safetyDetails.getEmployee());
            safety.setProjectId(safetyDetails.getProjectId());
            return ResponseEntity.ok(safetyRepository.save(safety));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSafety(@PathVariable Long id) {
        if (safetyRepository.existsById(id)) {
            safetyRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
