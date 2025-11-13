package com.buildsmart.repository;

import com.buildsmart.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {
    
    List<Material> findByCategory(String category);
    
    List<Material> findBySupplier(String supplier);
    
    List<Material> findByProjectId(Long projectId);
    
    @Query("SELECT m FROM Material m WHERE m.quantity < :threshold")
    List<Material> findLowStockMaterials(@Param("threshold") Integer threshold);
    
    @Query("SELECT m FROM Material m WHERE m.name LIKE %:name%")
    List<Material> findByNameContaining(@Param("name") String name);
}
