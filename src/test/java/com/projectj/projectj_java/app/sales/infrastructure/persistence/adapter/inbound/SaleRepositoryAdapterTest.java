package com.projectj.projectj_java.app.sales.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleStatus;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.adapter.outbound.SaleRepositoryAdapter;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.entity.SaleEntity;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.mapper.SalePersistenceMapper;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.repository.SpringDataSaleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleRepositoryAdapterTest {

    @Mock
    private SpringDataSaleRepository repository;

    @Mock
    private SalePersistenceMapper mapper;

    @InjectMocks
    private SaleRepositoryAdapter adapter;

    private SaleEntity entity1;
    private Sale domain1;

    @BeforeEach
    void setUp() {
        entity1 = SaleEntity.builder()
                .id(1L).clientId(5L).userId(1L)
                .totalAmount(new BigDecimal("1000.00"))
                .status(SaleStatus.PENDING)
                .build();

        domain1 = Sale.builder()
                .id(1L).clientId(5L).userId(1L)
                .totalAmount(new BigDecimal("1000.00"))
                .status(SaleStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("Should return all sales")
    void findAll_Successful() {
        when(repository.findAll()).thenReturn(List.of(entity1));
        when(mapper.toDomainList(List.of(entity1))).thenReturn(List.of(domain1));

        List<Sale> result = adapter.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Should return paged sales")
    void findAll_Paged_Successful() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<SaleEntity> entityPage = new PageImpl<>(List.of(entity1), pageable, 1);

        when(repository.findAll(pageable)).thenReturn(entityPage);
        when(mapper.toDomain(entity1)).thenReturn(domain1);

        Page<Sale> result = adapter.findAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).getId());
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("Should return sale by ID when found")
    void findById_Successful() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity1));
        when(mapper.toDomain(entity1)).thenReturn(domain1);

        Optional<Sale> result = adapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    @DisplayName("Should return empty when sale not found")
    void findById_NotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Optional<Sale> result = adapter.findById(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should save and return mapped domain")
    void save_Successful() {
        when(mapper.toEntity(domain1)).thenReturn(entity1);
        when(repository.save(entity1)).thenReturn(entity1);
        when(mapper.toDomain(entity1)).thenReturn(domain1);

        Sale result = adapter.save(domain1);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(repository).save(entity1);
    }

    @Test
    @DisplayName("Should find first PENDING sale by client ID")
    void findFirstByClientIdAndStatus_Successful() {
        when(repository.findFirstByClientIdAndStatus(5L, SaleStatus.PENDING))
                .thenReturn(Optional.of(entity1));
        when(mapper.toDomain(entity1)).thenReturn(domain1);

        Optional<Sale> result = adapter.findFirstByClientIdAndStatus(5L, SaleStatus.PENDING);

        assertTrue(result.isPresent());
        assertEquals(SaleStatus.PENDING, result.get().getStatus());
    }

    @Test
    @DisplayName("Should delete sale by ID")
    void deleteById_Successful() {
        adapter.deleteById(1L);
        verify(repository).deleteById(1L);
    }
}
