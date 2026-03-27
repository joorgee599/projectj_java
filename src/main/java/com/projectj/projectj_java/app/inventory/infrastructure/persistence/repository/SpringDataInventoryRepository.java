package com.projectj.projectj_java.app.inventory.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.inventory.infrastructure.persistence.entity.InventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataInventoryRepository extends JpaRepository<InventoryEntity, Long> {
    boolean existsByDocument(String document);
    boolean existsByDocumentAndIdNot(String document, Long id);
}
