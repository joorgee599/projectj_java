package com.projectj.projectj_java.app.inventory.application.usecase;

import com.projectj.projectj_java.app.inventory.domain.model.Inventory;

import java.util.List;

public interface InventoryUseCase {
    List<Inventory> getAll();
    Inventory getById(Long id);
    Inventory create(Inventory inventory);
    Inventory update(Long id, Inventory inventory);
    void delete(Long id);
    Inventory confirm(Long id);
    Inventory cancel(Long id);
}
