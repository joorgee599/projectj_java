package com.projectj.projectj_java.app.inventory.domain.port.out;

import com.projectj.projectj_java.app.inventory.domain.model.InventoryDetail;

import java.util.List;

public interface InventoryDetailRepositoryPort {
    List<InventoryDetail> findByInventoryId(Long inventoryId);
    InventoryDetail save(InventoryDetail detail);
    void saveAll(List<InventoryDetail> details);
    void deleteByInventoryId(Long inventoryId);
}
