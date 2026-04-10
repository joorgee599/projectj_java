package com.projectj.projectj_java.app.inventory.application.service;

import com.projectj.projectj_java.app.inventory.application.usecase.InventoryUseCase;
import com.projectj.projectj_java.app.inventory.domain.exception.InventoryException;
import com.projectj.projectj_java.app.inventory.domain.exception.InventoryExceptionMessages;
import com.projectj.projectj_java.app.inventory.domain.model.Inventory;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryDetail;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryStatus;
import com.projectj.projectj_java.app.inventory.domain.model.MovementType;
import com.projectj.projectj_java.app.inventory.domain.model.ProductStockInfo;
import com.projectj.projectj_java.app.inventory.domain.port.out.InventoryDetailRepositoryPort;
import com.projectj.projectj_java.app.inventory.domain.port.out.InventoryRepositoryPort;
import com.projectj.projectj_java.app.inventory.domain.port.out.ProductStockPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService implements InventoryUseCase {

    private final InventoryRepositoryPort inventoryRepositoryPort;
    private final InventoryDetailRepositoryPort detailRepositoryPort;
    private final ProductStockPort productStockPort;

    @Override
    public Page<Inventory> getAll(Pageable pageable) {
        Page<Inventory> page = inventoryRepositoryPort.findAll(pageable);
        page.getContent().forEach(inv ->
            inv.setDetails(detailRepositoryPort.findByInventoryId(inv.getId()))
        );
        return page;
    }

    @Override
    public List<Inventory> getAll() {
        List<Inventory> inventories = inventoryRepositoryPort.findAll();
        inventories.forEach(inv ->
            inv.setDetails(detailRepositoryPort.findByInventoryId(inv.getId()))
        );
        return inventories;
    }

    @Override
    public Inventory getById(Long id) {
        Inventory inventory = inventoryRepositoryPort.findById(id)
                .orElseThrow(() -> new InventoryException(
                        HttpStatus.NOT_FOUND,
                        InventoryExceptionMessages.INVENTORY_NOT_FOUND.getMessage()));
        inventory.setDetails(detailRepositoryPort.findByInventoryId(id));
        return inventory;
    }

    @Override
    @Transactional
    public Inventory create(Inventory inventory) {
        // Validate document uniqueness if provided
        if (inventory.getDocument() != null && !inventory.getDocument().isBlank()) {
            if (inventoryRepositoryPort.existsByDocument(inventory.getDocument())) {
                throw new InventoryException(
                        HttpStatus.BAD_REQUEST,
                        "Document number already exists");
            }
        }

        // Validate each detail
        validateDetails(inventory.getDetails());

        // Save header as DRAFT
        inventory.setStatus(InventoryStatus.DRAFT);
        Inventory saved = inventoryRepositoryPort.save(inventory);

        // Save details linked to the new inventory id
        if (inventory.getDetails() != null && !inventory.getDetails().isEmpty()) {
            inventory.getDetails().forEach(d -> d.setInventoryId(saved.getId()));
            detailRepositoryPort.saveAll(inventory.getDetails());
        }

        saved.setDetails(detailRepositoryPort.findByInventoryId(saved.getId()));
        return saved;
    }

    @Override
    @Transactional
    public Inventory update(Long id, Inventory inventory) {
        Inventory existing = inventoryRepositoryPort.findById(id)
                .orElseThrow(() -> new InventoryException(
                        HttpStatus.NOT_FOUND,
                        InventoryExceptionMessages.INVENTORY_NOT_FOUND.getMessage()));

        if (existing.getStatus() == InventoryStatus.CONFIRMED) {
            throw new InventoryException(
                    HttpStatus.BAD_REQUEST,
                    InventoryExceptionMessages.INVENTORY_ALREADY_CONFIRMED.getMessage());
        }

        if (existing.getStatus() == InventoryStatus.CANCELLED) {
            throw new InventoryException(
                    HttpStatus.BAD_REQUEST,
                    InventoryExceptionMessages.INVENTORY_ALREADY_CANCELLED.getMessage());
        }

        // Validate document uniqueness if changed
        if (inventory.getDocument() != null
                && !inventory.getDocument().equals(existing.getDocument())
                && inventoryRepositoryPort.existsByDocumentAndIdNot(inventory.getDocument(), id)) {
            throw new InventoryException(HttpStatus.BAD_REQUEST, "Document number already exists");
        }

        // Update header fields
        if (inventory.getDescription() != null) existing.setDescription(inventory.getDescription());
        if (inventory.getDocument() != null) existing.setDocument(inventory.getDocument());
        if (inventory.getReferenceType() != null) existing.setReferenceType(inventory.getReferenceType());
        if (inventory.getReferenceId() != null) existing.setReferenceId(inventory.getReferenceId());

        // Replace details if provided
        if (inventory.getDetails() != null && !inventory.getDetails().isEmpty()) {
            validateDetails(inventory.getDetails());
            detailRepositoryPort.deleteByInventoryId(id);
            inventory.getDetails().forEach(d -> d.setInventoryId(id));
            detailRepositoryPort.saveAll(inventory.getDetails());
        }

        existing.setId(id);
        Inventory saved = inventoryRepositoryPort.save(existing);
        saved.setDetails(detailRepositoryPort.findByInventoryId(id));
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Inventory existing = inventoryRepositoryPort.findById(id)
                .orElseThrow(() -> new InventoryException(
                        HttpStatus.NOT_FOUND,
                        InventoryExceptionMessages.INVENTORY_NOT_FOUND.getMessage()));

        if (existing.getStatus() == InventoryStatus.CONFIRMED) {
            throw new InventoryException(
                    HttpStatus.BAD_REQUEST,
                    InventoryExceptionMessages.INVENTORY_ALREADY_CONFIRMED.getMessage());
        }

        detailRepositoryPort.deleteByInventoryId(id);
        inventoryRepositoryPort.deleteById(id);
    }

    @Override
    @Transactional
    public Inventory confirm(Long id) {
        Inventory inventory = inventoryRepositoryPort.findById(id)
                .orElseThrow(() -> new InventoryException(
                        HttpStatus.NOT_FOUND,
                        InventoryExceptionMessages.INVENTORY_NOT_FOUND.getMessage()));

        if (inventory.getStatus() == InventoryStatus.CONFIRMED) {
            throw new InventoryException(
                    HttpStatus.BAD_REQUEST,
                    InventoryExceptionMessages.INVENTORY_ALREADY_CONFIRMED.getMessage());
        }

        if (inventory.getStatus() == InventoryStatus.CANCELLED) {
            throw new InventoryException(
                    HttpStatus.BAD_REQUEST,
                    InventoryExceptionMessages.INVENTORY_ALREADY_CANCELLED.getMessage());
        }

        List<InventoryDetail> details = detailRepositoryPort.findByInventoryId(id);

        // Validate stock for SALIDA and ENTRADA before applying any change
        for (InventoryDetail detail : details) {
            if (detail.getType() == MovementType.SALIDA || detail.getType() == MovementType.ENTRADA) {
                ProductStockInfo product = productStockPort.findById(detail.getProductId())
                        .orElseThrow(() -> new InventoryException(
                                HttpStatus.NOT_FOUND,
                                InventoryExceptionMessages.PRODUCT_NOT_FOUND.getMessage() + detail.getProductId()));
                if (detail.getType() == MovementType.SALIDA) {
                    if (product.stock() == null || product.stock() < detail.getQuantity()) {
                        throw new InventoryException(
                                HttpStatus.BAD_REQUEST,
                                InventoryExceptionMessages.INSUFFICIENT_STOCK.getMessage() + product.name());
                    }
                } else {
                    int currentStock = product.stock() == null ? 0 : product.stock();
                    if (product.maxStock() != null && (currentStock + detail.getQuantity()) > product.maxStock()) {
                        throw new InventoryException(
                                HttpStatus.BAD_REQUEST,
                                InventoryExceptionMessages.EXCEEDS_MAX_STOCK.getMessage() + product.name());
                    }
                }
            }
        }

        // Apply stock changes
        for (InventoryDetail detail : details) {
            ProductStockInfo product = productStockPort.findById(detail.getProductId())
                    .orElseThrow(() -> new InventoryException(
                            HttpStatus.NOT_FOUND,
                            InventoryExceptionMessages.PRODUCT_NOT_FOUND.getMessage() + detail.getProductId()));

            int currentStock = product.stock() == null ? 0 : product.stock();
            int newStock;

            if (detail.getType() == MovementType.ENTRADA) {
                newStock = currentStock + detail.getQuantity();
            } else if (detail.getType() == MovementType.SALIDA) {
                newStock = currentStock - detail.getQuantity();
            } else {
                newStock = detail.getQuantity(); // AJUSTE sets absolute value
            }

            productStockPort.updateStock(detail.getProductId(), newStock);
        }

        inventory.setStatus(InventoryStatus.CONFIRMED);
        Inventory saved = inventoryRepositoryPort.save(inventory);
        saved.setDetails(details);
        return saved;
    }

    @Override
    @Transactional
    public Inventory cancel(Long id) {
        Inventory inventory = inventoryRepositoryPort.findById(id)
                .orElseThrow(() -> new InventoryException(
                        HttpStatus.NOT_FOUND,
                        InventoryExceptionMessages.INVENTORY_NOT_FOUND.getMessage()));

        if (inventory.getStatus() == InventoryStatus.CANCELLED) {
            throw new InventoryException(
                    HttpStatus.BAD_REQUEST,
                    InventoryExceptionMessages.INVENTORY_ALREADY_CANCELLED.getMessage());
        }

        if (inventory.getStatus() == InventoryStatus.CONFIRMED) {
            // Reverse stock changes
            List<InventoryDetail> details = detailRepositoryPort.findByInventoryId(id);
            for (InventoryDetail detail : details) {
                productStockPort.findById(detail.getProductId()).ifPresent(product -> {
                    int currentStock = product.stock() == null ? 0 : product.stock();
                    int newStock;
                    if (detail.getType() == MovementType.ENTRADA) {
                        newStock = currentStock - detail.getQuantity();
                    } else if (detail.getType() == MovementType.SALIDA) {
                        newStock = currentStock + detail.getQuantity();
                    } else {
                        newStock = currentStock; // AJUSTE reversal is a no-op
                    }
                    productStockPort.updateStock(detail.getProductId(), newStock);
                });
            }
        }

        inventory.setStatus(InventoryStatus.CANCELLED);
        Inventory saved = inventoryRepositoryPort.save(inventory);
        saved.setDetails(detailRepositoryPort.findByInventoryId(id));
        return saved;
    }

    // --- private helpers ---

    private void validateDetails(List<InventoryDetail> details) {
        if (details == null || details.isEmpty()) return;
        for (InventoryDetail d : details) {
            if (d.getQuantity() == null || d.getQuantity() <= 0) {
                throw new InventoryException(
                        HttpStatus.BAD_REQUEST,
                        InventoryExceptionMessages.INVALID_QUANTITY.getMessage());
            }
            if (d.getProductId() == null) {
                throw new InventoryException(
                        HttpStatus.BAD_REQUEST,
                        "Product id is required for each detail line");
            }
        }
    }
}
