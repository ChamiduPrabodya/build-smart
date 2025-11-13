package com.buildsmart.controller;

import com.buildsmart.entity.Material;
import com.buildsmart.repository.MaterialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/materials")
@CrossOrigin(origins = "*")
public class MaterialController {

    @Autowired
    private MaterialRepository materialRepository;

    @GetMapping
    public List<Material> getAllMaterials() {
        return materialRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Material> getMaterialById(@PathVariable Long id) {
        Optional<Material> material = materialRepository.findById(id);
        return material.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/category/{category}")
    public List<Material> getMaterialsByCategory(@PathVariable String category) {
        return materialRepository.findByCategory(category);
    }

    @GetMapping("/supplier/{supplier}")
    public List<Material> getMaterialsBySupplier(@PathVariable String supplier) {
        return materialRepository.findBySupplier(supplier);
    }

    @GetMapping("/project/{projectId}")
    public List<Material> getMaterialsByProject(@PathVariable Long projectId) {
        return materialRepository.findByProjectId(projectId);
    }

    @GetMapping("/low-stock/{threshold}")
    public List<Material> getLowStockMaterials(@PathVariable Integer threshold) {
        return materialRepository.findLowStockMaterials(threshold);
    }

    @GetMapping("/search")
    public List<Material> searchMaterialsByName(@RequestParam String name) {
        return materialRepository.findByNameContaining(name);
    }

    @PostMapping
    public Material createMaterial(@Valid @RequestBody Material material) {
        return materialRepository.save(material);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Material> updateMaterial(@PathVariable Long id, @Valid @RequestBody Material materialDetails) {
        Optional<Material> optionalMaterial = materialRepository.findById(id);
        if (optionalMaterial.isPresent()) {
            Material material = optionalMaterial.get();
            material.setName(materialDetails.getName());
            material.setCategory(materialDetails.getCategory());
            material.setQuantity(materialDetails.getQuantity());
            material.setUnit(materialDetails.getUnit());
            material.setSupplier(materialDetails.getSupplier());
            material.setProjectId(materialDetails.getProjectId());
            return ResponseEntity.ok(materialRepository.save(material));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Long id) {
        if (materialRepository.existsById(id)) {
            materialRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
