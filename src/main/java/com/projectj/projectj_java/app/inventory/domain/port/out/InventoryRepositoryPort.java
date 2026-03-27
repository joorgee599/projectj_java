package com.projectj.projectj_java.app.inventory.domain.port.out;

import com.projectj.projectj_java.app.inventory.domain.model.Inventory;

import java.util.List;
import java.util.Optional;

public interface InventoryRepositoryPort {
    List<Inventory> findAll();
    Optional<Inventory> findById(Long id);
    Inventory save(Inventory inventory);
    void deleteById(Long id);
    boolean existsByDocument(String document);
    boolean existsByDocumentAndIdNot(String document, Long id);
}
