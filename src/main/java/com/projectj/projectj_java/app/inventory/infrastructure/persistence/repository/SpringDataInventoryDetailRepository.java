package com.projectj.projectj_java.app.inventory.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.inventory.infrastructure.persistence.entity.InventoryDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataInventoryDetailRepository extends JpaRepository<InventoryDetailEntity, Long> {
    List<InventoryDetailEntity> findByInventoryId(Long inventoryId);
    void deleteByInventoryId(Long inventoryId);
}
