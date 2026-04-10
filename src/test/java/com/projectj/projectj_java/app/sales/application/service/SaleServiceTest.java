package com.projectj.projectj_java.app.sales.application.service;

import com.projectj.projectj_java.app.sales.domain.exception.SaleException;
import com.projectj.projectj_java.app.sales.domain.model.ProductSaleInfo;
import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleDetail;
import com.projectj.projectj_java.app.sales.domain.model.SaleStatus;
import com.projectj.projectj_java.app.sales.domain.port.out.ProductPort;
import com.projectj.projectj_java.app.sales.domain.port.out.SaleDetailRepositoryPort;
import com.projectj.projectj_java.app.sales.domain.port.out.SaleRepositoryPort;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepositoryPort saleRepositoryPort;

    @Mock
    private SaleDetailRepositoryPort saleDetailRepositoryPort;

    @Mock
    private ProductPort productPort;

    @InjectMocks
    private SaleService saleService;

    private Sale sale1;
    private SaleDetail detail1;
    private ProductSaleInfo product1;

    @BeforeEach
    void setUp() {
        product1 = new ProductSaleInfo(10L, "Laptop", new BigDecimal("1000.00"), 20);

        detail1 = SaleDetail.builder()
                .id(1L).saleId(1L).productId(10L)
                .quantity(2)
                .unitPrice(new BigDecimal("1000.00"))
                .subtotal(new BigDecimal("2000.00"))
                .build();

        sale1 = Sale.builder()
                .id(1L).clientId(5L).userId(1L)
                .totalAmount(new BigDecimal("2000.00"))
                .paymentMethod("CASH")
                .status(SaleStatus.PENDING)
                .details(List.of(detail1))
                .build();
    }

    // --- getAll ---

    @Test
    @DisplayName("Should return all sales with their details")
    void getAll_Successful() {
        when(saleRepositoryPort.findAll()).thenReturn(List.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1));

        List<Sale> result = saleService.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertNotNull(result.get(0).getDetails());
        verify(saleRepositoryPort).findAll();
        verify(saleDetailRepositoryPort).findBySaleId(1L);
    }

    @Test
    @DisplayName("Should return paginated sales with their details")
    void getAll_Paged_Successful() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Sale> page = new PageImpl<>(List.of(sale1), pageable, 1);

        when(saleRepositoryPort.findAll(pageable)).thenReturn(page);
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1));

        Page<Sale> result = saleService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertNotNull(result.getContent().get(0).getDetails());
        verify(saleRepositoryPort).findAll(pageable);
        verify(saleDetailRepositoryPort).findBySaleId(1L);
    }

    // --- getById ---

    @Test
    @DisplayName("Should return sale by ID with details")
    void getById_Successful() {
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1));

        Sale result = saleService.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1, result.getDetails().size());
        verify(saleRepositoryPort).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when sale not found")
    void getById_NotFound() {
        when(saleRepositoryPort.findById(99L)).thenReturn(Optional.empty());

        assertThrows(SaleException.class, () -> saleService.getById(99L));
    }

    // --- getByClientId ---

    @Test
    @DisplayName("Should return all sales for a client")
    void getByClientId_Successful() {
        when(saleRepositoryPort.findByClientId(5L)).thenReturn(List.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1));

        List<Sale> result = saleService.getByClientId(5L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(saleRepositoryPort).findByClientId(5L);
    }

    // --- create ---

    @Test
    @DisplayName("Should create sale with no items and return PENDING status")
    void create_Successful_NoDetails() {
        Sale newSale = Sale.builder().clientId(5L).userId(1L).paymentMethod("CASH").build();
        Sale savedSale = Sale.builder().id(2L).clientId(5L).userId(1L)
                .status(SaleStatus.PENDING).totalAmount(BigDecimal.ZERO).build();

        when(saleRepositoryPort.save(any())).thenReturn(savedSale);

        Sale result = saleService.create(newSale);

        assertNotNull(result);
        assertEquals(SaleStatus.PENDING, result.getStatus());
        verify(saleRepositoryPort).save(any());
    }

    @Test
    @DisplayName("Should create sale with items, snapshot product price, and calculate total")
    void create_Successful_WithDetails() {
        SaleDetail detailReq = SaleDetail.builder().productId(10L).quantity(3).build();
        Sale newSale = Sale.builder().clientId(5L).userId(1L).details(List.of(detailReq)).build();
        Sale savedHeader = Sale.builder().id(2L).clientId(5L).userId(1L)
                .status(SaleStatus.PENDING).totalAmount(BigDecimal.ZERO).build();
        SaleDetail savedDetail = SaleDetail.builder().id(1L).saleId(2L).productId(10L)
                .quantity(3).unitPrice(new BigDecimal("1000.00"))
                .subtotal(new BigDecimal("3000.00")).build();

        when(productPort.findById(10L)).thenReturn(Optional.of(product1));
        when(saleRepositoryPort.save(any())).thenReturn(savedHeader);
        when(saleDetailRepositoryPort.findBySaleId(2L)).thenReturn(List.of(savedDetail));

        Sale result = saleService.create(newSale);

        assertNotNull(result);
        verify(saleDetailRepositoryPort).saveAll(anyList());
        verify(saleRepositoryPort, times(2)).save(any()); // header + total recalc
    }

    // --- delete ---

    @Test
    @DisplayName("Should delete PENDING sale")
    void delete_Successful() {
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));

        saleService.delete(1L);

        verify(saleDetailRepositoryPort).deleteBySaleId(1L);
        verify(saleRepositoryPort).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting a CONFIRMED sale")
    void delete_ConfirmedSale_ThrowsException() {
        sale1.setStatus(SaleStatus.CONFIRMED);
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));

        assertThrows(SaleException.class, () -> saleService.delete(1L));
        verify(saleRepositoryPort, never()).deleteById(any());
    }

    // --- confirm ---

    @Test
    @DisplayName("Should confirm PENDING sale and deduct stock")
    void confirm_Successful() {
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1));
        when(productPort.findById(10L)).thenReturn(Optional.of(product1));
        when(saleRepositoryPort.save(any())).thenReturn(sale1);

        Sale result = saleService.confirm(1L);

        assertNotNull(result);
        verify(productPort).updateStock(10L, 18); // 20 - 2
        verify(saleRepositoryPort).save(any());
    }

    @Test
    @DisplayName("Should throw exception when confirming already confirmed sale")
    void confirm_AlreadyConfirmed() {
        sale1.setStatus(SaleStatus.CONFIRMED);
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));

        assertThrows(SaleException.class, () -> saleService.confirm(1L));
        verify(productPort, never()).updateStock(any(), anyInt());
    }

    @Test
    @DisplayName("Should throw exception when confirming already cancelled sale")
    void confirm_AlreadyCancelled() {
        sale1.setStatus(SaleStatus.CANCELLED);
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));

        assertThrows(SaleException.class, () -> saleService.confirm(1L));
    }

    @Test
    @DisplayName("Should throw exception when confirming a sale with no items")
    void confirm_EmptyCart() {
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(new ArrayList<>());

        assertThrows(SaleException.class, () -> saleService.confirm(1L));
        verify(productPort, never()).updateStock(any(), anyInt());
    }

    @Test
    @DisplayName("Should throw exception when stock is insufficient on confirm")
    void confirm_InsufficientStock() {
        ProductSaleInfo lowStock = new ProductSaleInfo(10L, "Laptop", new BigDecimal("1000.00"), 1);
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1));
        when(productPort.findById(10L)).thenReturn(Optional.of(lowStock));

        assertThrows(SaleException.class, () -> saleService.confirm(1L));
        verify(productPort, never()).updateStock(any(), anyInt());
    }

    // --- cancel ---

    @Test
    @DisplayName("Should cancel PENDING sale without reversing stock")
    void cancel_PendingSale() {
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1));
        when(saleRepositoryPort.save(any())).thenReturn(sale1);

        Sale result = saleService.cancel(1L);

        assertNotNull(result);
        verify(productPort, never()).updateStock(any(), anyInt());
    }

    @Test
    @DisplayName("Should cancel CONFIRMED sale and restore stock")
    void cancel_ConfirmedSale_RestoresStock() {
        sale1.setStatus(SaleStatus.CONFIRMED);
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1));
        when(productPort.findById(10L)).thenReturn(Optional.of(product1));
        when(saleRepositoryPort.save(any())).thenReturn(sale1);

        saleService.cancel(1L);

        verify(productPort).updateStock(10L, 22); // 20 + 2 (restore)
    }

    @Test
    @DisplayName("Should throw exception when cancelling already cancelled sale")
    void cancel_AlreadyCancelled() {
        sale1.setStatus(SaleStatus.CANCELLED);
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));

        assertThrows(SaleException.class, () -> saleService.cancel(1L));
    }

    // --- getOrCreateCart ---

    @Test
    @DisplayName("Should return existing PENDING cart for client")
    void getOrCreateCart_ExistingCart() {
        when(saleRepositoryPort.findFirstByClientIdAndStatus(5L, SaleStatus.PENDING))
                .thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1));

        Sale result = saleService.getOrCreateCart(5L, 1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(saleRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should create new cart when no PENDING sale exists for client")
    void getOrCreateCart_NewCart() {
        Sale newCart = Sale.builder().id(2L).clientId(5L).userId(1L)
                .status(SaleStatus.PENDING).totalAmount(BigDecimal.ZERO).build();

        when(saleRepositoryPort.findFirstByClientIdAndStatus(5L, SaleStatus.PENDING))
                .thenReturn(Optional.empty());
        when(saleRepositoryPort.save(any())).thenReturn(newCart);

        Sale result = saleService.getOrCreateCart(5L, 1L);

        assertNotNull(result);
        assertEquals(2L, result.getId());
        verify(saleRepositoryPort).save(any());
    }

    // --- addItem ---

    @Test
    @DisplayName("Should add new item to cart with price snapshot")
    void addItem_NewProduct() {
        SaleDetail newItem = SaleDetail.builder().productId(10L).quantity(1).build();
        Sale updatedSale = Sale.builder().id(1L).clientId(5L).userId(1L)
                .status(SaleStatus.PENDING).totalAmount(new BigDecimal("1000.00")).build();

        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(new ArrayList<>());
        when(productPort.findById(10L)).thenReturn(Optional.of(product1));
        when(saleDetailRepositoryPort.save(any())).thenReturn(newItem);
        when(saleRepositoryPort.save(any())).thenReturn(updatedSale);

        Sale result = saleService.addItem(1L, newItem);

        assertNotNull(result);
        verify(saleDetailRepositoryPort).save(any());
    }

    @Test
    @DisplayName("Should increment quantity when same product already in cart")
    void addItem_ExistingProduct_IncrementsQuantity() {
        SaleDetail newItem = SaleDetail.builder().productId(10L).quantity(3).build();

        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1)); // product already in cart
        when(productPort.findById(10L)).thenReturn(Optional.of(product1));
        when(saleDetailRepositoryPort.save(any())).thenReturn(detail1);
        when(saleRepositoryPort.save(any())).thenReturn(sale1);

        saleService.addItem(1L, newItem);

        verify(saleDetailRepositoryPort).save(argThat(d -> d.getQuantity() == 5)); // 2 + 3
    }

    @Test
    @DisplayName("Should throw exception when adding item to non-PENDING sale")
    void addItem_NotPendingSale() {
        sale1.setStatus(SaleStatus.CONFIRMED);
        SaleDetail newItem = SaleDetail.builder().productId(10L).quantity(1).build();
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));

        assertThrows(SaleException.class, () -> saleService.addItem(1L, newItem));
    }

    // --- updateItem ---

    @Test
    @DisplayName("Should update item quantity")
    void updateItem_Successful() {
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findById(1L)).thenReturn(Optional.of(detail1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(List.of(detail1));
        when(saleRepositoryPort.save(any())).thenReturn(sale1);

        Sale result = saleService.updateItem(1L, 1L, 5);

        assertNotNull(result);
        verify(saleDetailRepositoryPort).save(argThat(d -> d.getQuantity() == 5));
    }

    @Test
    @DisplayName("Should remove item when quantity is 0")
    void updateItem_ZeroQuantity_RemovesItem() {
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findById(1L)).thenReturn(Optional.of(detail1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(new ArrayList<>());
        when(saleRepositoryPort.save(any())).thenReturn(sale1);

        saleService.updateItem(1L, 1L, 0);

        verify(saleDetailRepositoryPort).deleteById(1L);
        verify(saleDetailRepositoryPort, never()).save(any());
    }

    // --- removeItem ---

    @Test
    @DisplayName("Should remove item from cart")
    void removeItem_Successful() {
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));
        when(saleDetailRepositoryPort.findById(1L)).thenReturn(Optional.of(detail1));
        when(saleDetailRepositoryPort.findBySaleId(1L)).thenReturn(new ArrayList<>());
        when(saleRepositoryPort.save(any())).thenReturn(sale1);

        Sale result = saleService.removeItem(1L, 1L);

        assertNotNull(result);
        verify(saleDetailRepositoryPort).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when removing item from non-PENDING sale")
    void removeItem_NotPendingSale() {
        sale1.setStatus(SaleStatus.CONFIRMED);
        when(saleRepositoryPort.findById(1L)).thenReturn(Optional.of(sale1));

        assertThrows(SaleException.class, () -> saleService.removeItem(1L, 1L));
        verify(saleDetailRepositoryPort, never()).deleteById(any());
    }
}
