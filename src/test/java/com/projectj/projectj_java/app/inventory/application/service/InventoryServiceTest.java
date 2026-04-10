package com.projectj.projectj_java.app.inventory.application.service;

import com.projectj.projectj_java.app.inventory.domain.exception.InventoryException;
import com.projectj.projectj_java.app.inventory.domain.model.Inventory;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryDetail;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryStatus;
import com.projectj.projectj_java.app.inventory.domain.model.MovementType;
import com.projectj.projectj_java.app.inventory.domain.model.ProductStockInfo;
import com.projectj.projectj_java.app.inventory.domain.port.out.InventoryDetailRepositoryPort;
import com.projectj.projectj_java.app.inventory.domain.port.out.InventoryRepositoryPort;
import com.projectj.projectj_java.app.inventory.domain.port.out.ProductStockPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepositoryPort inventoryRepositoryPort;

    @Mock
    private InventoryDetailRepositoryPort detailRepositoryPort;

    @Mock
    private ProductStockPort productStockPort;

    @InjectMocks
    private InventoryService inventoryService;

    private Inventory inventory1;
    private InventoryDetail detail1;

    @BeforeEach
    void setUp() {
        detail1 = InventoryDetail.builder()
                .id(1L).inventoryId(1L).productId(10L)
                .type(MovementType.ENTRADA).quantity(5).build();

        inventory1 = Inventory.builder()
                .id(1L).userId(1L).document("INV-001")
                .status(InventoryStatus.DRAFT)
                .details(List.of(detail1)).build();
    }

    // --- getAll ---

    @Test
    @DisplayName("Should return all inventories with their details")
    void getAll_Successful() {
        when(inventoryRepositoryPort.findAll()).thenReturn(List.of(inventory1));
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(detail1));

        List<Inventory> result = inventoryService.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(inventoryRepositoryPort).findAll();
    }

    @Test
    @DisplayName("Should return paginated inventories with their details")
    void getAll_Paged_Successful() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Inventory> page = new PageImpl<>(List.of(inventory1), pageable, 1);

        when(inventoryRepositoryPort.findAll(pageable)).thenReturn(page);
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(detail1));

        Page<Inventory> result = inventoryService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertNotNull(result.getContent().get(0).getDetails());
        verify(inventoryRepositoryPort).findAll(pageable);
        verify(detailRepositoryPort).findByInventoryId(1L);
    }

    // --- getById ---

    @Test
    @DisplayName("Should return inventory by ID with details")
    void getById_Successful() {
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(detail1));

        Inventory result = inventoryService.getById(1L);

        assertNotNull(result);
        assertEquals("INV-001", result.getDocument());
        verify(inventoryRepositoryPort).findById(1L);
    }

    @Test
    @DisplayName("Should throw InventoryException when inventory not found by ID")
    void getById_NotFound() {
        when(inventoryRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(InventoryException.class, () -> inventoryService.getById(999L));
        verify(inventoryRepositoryPort).findById(999L);
    }

    // --- create ---

    @Test
    @DisplayName("Should create inventory as DRAFT with details")
    void create_Successful() {
        Inventory input = Inventory.builder()
                .userId(1L).document("INV-002").details(List.of(detail1)).build();
        Inventory saved = Inventory.builder()
                .id(2L).userId(1L).document("INV-002").status(InventoryStatus.DRAFT).build();

        when(inventoryRepositoryPort.existsByDocument("INV-002")).thenReturn(false);
        when(inventoryRepositoryPort.save(any())).thenReturn(saved);
        when(detailRepositoryPort.findByInventoryId(2L)).thenReturn(List.of(detail1));

        Inventory result = inventoryService.create(input);

        assertNotNull(result);
        assertEquals(InventoryStatus.DRAFT, result.getStatus());
        verify(inventoryRepositoryPort).save(any());
        verify(detailRepositoryPort).saveAll(any());
    }

    @Test
    @DisplayName("Should throw exception when document already exists on create")
    void create_DuplicateDocument() {
        Inventory input = Inventory.builder()
                .userId(1L).document("INV-001").details(List.of(detail1)).build();
        when(inventoryRepositoryPort.existsByDocument("INV-001")).thenReturn(true);

        assertThrows(InventoryException.class, () -> inventoryService.create(input));
        verify(inventoryRepositoryPort, never()).save(any());
    }

    // --- update ---

    @Test
    @DisplayName("Should update DRAFT inventory description successfully")
    void update_Successful() {
        Inventory updates = Inventory.builder().description("Updated").build();
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));
        when(inventoryRepositoryPort.save(any())).thenReturn(inventory1);
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(detail1));

        Inventory result = inventoryService.update(1L, updates);

        assertNotNull(result);
        verify(inventoryRepositoryPort).save(any());
    }

    @Test
    @DisplayName("Should throw exception when updating a confirmed inventory")
    void update_AlreadyConfirmed() {
        inventory1.setStatus(InventoryStatus.CONFIRMED);
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));

        assertThrows(InventoryException.class, () -> inventoryService.update(1L, new Inventory()));
        verify(inventoryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when updating a cancelled inventory")
    void update_AlreadyCancelled() {
        inventory1.setStatus(InventoryStatus.CANCELLED);
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));

        assertThrows(InventoryException.class, () -> inventoryService.update(1L, new Inventory()));
        verify(inventoryRepositoryPort, never()).save(any());
    }

    // --- delete ---

    @Test
    @DisplayName("Should delete DRAFT inventory successfully")
    void delete_Successful() {
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));
        doNothing().when(detailRepositoryPort).deleteByInventoryId(1L);
        doNothing().when(inventoryRepositoryPort).deleteById(1L);

        inventoryService.delete(1L);

        verify(detailRepositoryPort).deleteByInventoryId(1L);
        verify(inventoryRepositoryPort).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting a confirmed inventory")
    void delete_AlreadyConfirmed() {
        inventory1.setStatus(InventoryStatus.CONFIRMED);
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));

        assertThrows(InventoryException.class, () -> inventoryService.delete(1L));
        verify(inventoryRepositoryPort, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should throw exception when inventory not found on delete")
    void delete_NotFound() {
        when(inventoryRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(InventoryException.class, () -> inventoryService.delete(999L));
    }

    // --- confirm ---

    @Test
    @DisplayName("Should confirm DRAFT inventory and apply ENTRADA stock change")
    void confirm_Successful_Entrada() {
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(detail1));
        when(productStockPort.findById(10L)).thenReturn(Optional.of(new ProductStockInfo(10L, "Product A", 20, null, null)));
        when(inventoryRepositoryPort.save(any())).thenReturn(inventory1);

        Inventory result = inventoryService.confirm(1L);

        assertNotNull(result);
        verify(productStockPort).updateStock(10L, 25); // 20 + 5
    }

    @Test
    @DisplayName("Should confirm DRAFT inventory and apply SALIDA stock change")
    void confirm_Successful_Salida() {
        InventoryDetail salidaDetail = InventoryDetail.builder()
                .id(2L).inventoryId(1L).productId(10L).type(MovementType.SALIDA).quantity(3).build();
        Inventory inv = Inventory.builder().id(1L).userId(1L).status(InventoryStatus.DRAFT).build();

        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inv));
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(salidaDetail));
        when(productStockPort.findById(10L)).thenReturn(Optional.of(new ProductStockInfo(10L, "Product A", 20, null, null)));
        when(inventoryRepositoryPort.save(any())).thenReturn(inv);

        Inventory result = inventoryService.confirm(1L);

        assertNotNull(result);
        verify(productStockPort).updateStock(10L, 17); // 20 - 3
    }

    @Test
    @DisplayName("Should confirm DRAFT inventory and apply AJUSTE stock change")
    void confirm_Successful_Ajuste() {
        InventoryDetail ajusteDetail = InventoryDetail.builder()
                .id(3L).inventoryId(1L).productId(10L).type(MovementType.AJUSTE).quantity(15).build();
        Inventory inv = Inventory.builder().id(1L).userId(1L).status(InventoryStatus.DRAFT).build();

        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inv));
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(ajusteDetail));
        when(productStockPort.findById(10L)).thenReturn(Optional.of(new ProductStockInfo(10L, "Product A", 20, null, null)));
        when(inventoryRepositoryPort.save(any())).thenReturn(inv);

        inventoryService.confirm(1L);

        verify(productStockPort).updateStock(10L, 15); // absolute value
    }

    @Test
    @DisplayName("Should throw exception when stock is insufficient for SALIDA on confirm")
    void confirm_InsufficientStock() {
        InventoryDetail salidaDetail = InventoryDetail.builder()
                .id(2L).inventoryId(1L).productId(10L).type(MovementType.SALIDA).quantity(50).build();
        Inventory inv = Inventory.builder().id(1L).userId(1L).status(InventoryStatus.DRAFT).build();

        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inv));
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(salidaDetail));
        when(productStockPort.findById(10L)).thenReturn(Optional.of(new ProductStockInfo(10L, "Product A", 10, null, null)));

        assertThrows(InventoryException.class, () -> inventoryService.confirm(1L));
        verify(productStockPort, never()).updateStock(any(), anyInt());
    }

    @Test
    @DisplayName("Should throw exception when ENTRADA would exceed max stock")
    void confirm_ExceedsMaxStock() {
        InventoryDetail entradaDetail = InventoryDetail.builder()
                .id(4L).inventoryId(1L).productId(10L).type(MovementType.ENTRADA).quantity(500).build();
        Inventory inv = Inventory.builder().id(1L).userId(1L).status(InventoryStatus.DRAFT).build();

        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inv));
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(entradaDetail));
        when(productStockPort.findById(10L)).thenReturn(Optional.of(new ProductStockInfo(10L, "Product A", 20, 5, 100)));

        assertThrows(InventoryException.class, () -> inventoryService.confirm(1L));
        verify(productStockPort, never()).updateStock(any(), anyInt());
    }

    @Test
    @DisplayName("Should throw exception when confirming an already confirmed inventory")
    void confirm_AlreadyConfirmed() {
        inventory1.setStatus(InventoryStatus.CONFIRMED);
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));

        assertThrows(InventoryException.class, () -> inventoryService.confirm(1L));
    }

    @Test
    @DisplayName("Should throw exception when confirming an already cancelled inventory")
    void confirm_AlreadyCancelled() {
        inventory1.setStatus(InventoryStatus.CANCELLED);
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));

        assertThrows(InventoryException.class, () -> inventoryService.confirm(1L));
    }

    // --- cancel ---

    @Test
    @DisplayName("Should cancel DRAFT inventory without reversing stock")
    void cancel_DraftInventory() {
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));
        when(inventoryRepositoryPort.save(any())).thenReturn(inventory1);
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(detail1));

        Inventory result = inventoryService.cancel(1L);

        assertNotNull(result);
        verify(productStockPort, never()).findById(any());
        verify(productStockPort, never()).updateStock(any(), anyInt());
    }

    @Test
    @DisplayName("Should cancel CONFIRMED inventory and reverse ENTRADA stock")
    void cancel_ConfirmedInventory_ReversesEntrada() {
        inventory1.setStatus(InventoryStatus.CONFIRMED);
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));
        when(detailRepositoryPort.findByInventoryId(1L)).thenReturn(List.of(detail1));
        when(productStockPort.findById(10L)).thenReturn(Optional.of(new ProductStockInfo(10L, "Product A", 25, null, null)));
        when(inventoryRepositoryPort.save(any())).thenReturn(inventory1);

        inventoryService.cancel(1L);

        verify(productStockPort).updateStock(10L, 20); // 25 - 5 (reverse ENTRADA)
    }

    @Test
    @DisplayName("Should throw exception when cancelling an already cancelled inventory")
    void cancel_AlreadyCancelled() {
        inventory1.setStatus(InventoryStatus.CANCELLED);
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(inventory1));

        assertThrows(InventoryException.class, () -> inventoryService.cancel(1L));
    }
}
