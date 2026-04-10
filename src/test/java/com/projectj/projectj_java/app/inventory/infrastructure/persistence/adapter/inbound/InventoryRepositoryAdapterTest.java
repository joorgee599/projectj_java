package com.projectj.projectj_java.app.inventory.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.inventory.domain.model.Inventory;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryDetail;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryStatus;
import com.projectj.projectj_java.app.inventory.domain.model.MovementType;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.adapter.outbound.InventoryDetailRepositoryAdapter;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.adapter.outbound.InventoryRepositoryAdapter;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.entity.InventoryDetailEntity;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.entity.InventoryEntity;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.mapper.InventoryDetailPersistenceMapper;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.mapper.InventoryPersistenceMapper;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.repository.SpringDataInventoryDetailRepository;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.repository.SpringDataInventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryRepositoryAdapterTest {

    // --- InventoryRepositoryAdapter ---

    @Mock
    private SpringDataInventoryRepository inventoryRepository;

    @Mock
    private InventoryPersistenceMapper inventoryMapper;

    @InjectMocks
    private InventoryRepositoryAdapter inventoryAdapter;

    private InventoryEntity inventoryEntity;
    private Inventory inventoryDomain;

    @BeforeEach
    void setUp() {
        inventoryEntity = InventoryEntity.builder()
                .id(1L).userId(1L).document("INV-001").status(InventoryStatus.DRAFT).build();
        inventoryDomain = Inventory.builder()
                .id(1L).userId(1L).document("INV-001").status(InventoryStatus.DRAFT).build();
    }

    @Test
    @DisplayName("findAll should return mapped domain list")
    void findAll_ShouldReturnDomainList() {
        when(inventoryRepository.findAll()).thenReturn(List.of(inventoryEntity));
        when(inventoryMapper.toDomainList(List.of(inventoryEntity))).thenReturn(List.of(inventoryDomain));

        List<Inventory> result = inventoryAdapter.findAll();

        assertEquals(1, result.size());
        assertEquals("INV-001", result.get(0).getDocument());
    }

    @Test
    @DisplayName("findAll paged should return mapped page of domain objects")
    void findAll_Paged_ShouldReturnPagedDomain() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<InventoryEntity> entityPage = new PageImpl<>(List.of(inventoryEntity), pageable, 1);

        when(inventoryRepository.findAll(pageable)).thenReturn(entityPage);
        when(inventoryMapper.toDomain(inventoryEntity)).thenReturn(inventoryDomain);

        Page<Inventory> result = inventoryAdapter.findAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("INV-001", result.getContent().get(0).getDocument());
        verify(inventoryRepository).findAll(pageable);
    }

    @Test
    @DisplayName("findById should return mapped domain when found")
    void findById_ShouldReturnDomain() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(inventoryEntity));
        when(inventoryMapper.toDomain(inventoryEntity)).thenReturn(inventoryDomain);

        Optional<Inventory> result = inventoryAdapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    @DisplayName("findById should return empty when not found")
    void findById_ShouldReturnEmpty() {
        when(inventoryRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Inventory> result = inventoryAdapter.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("save should persist and return mapped domain")
    void save_ShouldReturnSavedDomain() {
        when(inventoryMapper.toEntity(inventoryDomain)).thenReturn(inventoryEntity);
        when(inventoryRepository.save(inventoryEntity)).thenReturn(inventoryEntity);
        when(inventoryMapper.toDomain(inventoryEntity)).thenReturn(inventoryDomain);

        Inventory result = inventoryAdapter.save(inventoryDomain);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(inventoryRepository).save(inventoryEntity);
    }

    @Test
    @DisplayName("deleteById should call repository")
    void deleteById_ShouldCallRepository() {
        doNothing().when(inventoryRepository).deleteById(1L);

        inventoryAdapter.deleteById(1L);

        verify(inventoryRepository).deleteById(1L);
    }

    @Test
    @DisplayName("existsByDocument should return true when document exists")
    void existsByDocument_ShouldReturnTrue() {
        when(inventoryRepository.existsByDocument("INV-001")).thenReturn(true);

        assertTrue(inventoryAdapter.existsByDocument("INV-001"));
    }

    @Test
    @DisplayName("existsByDocumentAndIdNot should return false when no conflict")
    void existsByDocumentAndIdNot_ShouldReturnFalse() {
        when(inventoryRepository.existsByDocumentAndIdNot("INV-001", 1L)).thenReturn(false);

        assertFalse(inventoryAdapter.existsByDocumentAndIdNot("INV-001", 1L));
    }
}

@ExtendWith(MockitoExtension.class)
class InventoryDetailRepositoryAdapterTest {

    @Mock
    private SpringDataInventoryDetailRepository detailRepository;

    @Mock
    private InventoryDetailPersistenceMapper detailMapper;

    @InjectMocks
    private InventoryDetailRepositoryAdapter detailAdapter;

    private InventoryDetailEntity detailEntity;
    private InventoryDetail detailDomain;

    @BeforeEach
    void setUp() {
        detailEntity = InventoryDetailEntity.builder()
                .id(1L).inventoryId(1L).productId(10L)
                .type(MovementType.ENTRADA).quantity(5).build();
        detailDomain = InventoryDetail.builder()
                .id(1L).inventoryId(1L).productId(10L)
                .type(MovementType.ENTRADA).quantity(5).build();
    }

    @Test
    @DisplayName("findByInventoryId should return mapped domain list")
    void findByInventoryId_ShouldReturnDetails() {
        when(detailRepository.findByInventoryId(1L)).thenReturn(List.of(detailEntity));
        when(detailMapper.toDomainList(List.of(detailEntity))).thenReturn(List.of(detailDomain));

        List<InventoryDetail> result = detailAdapter.findByInventoryId(1L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getProductId());
    }

    @Test
    @DisplayName("save should persist and return mapped domain")
    void save_ShouldReturnSavedDetail() {
        when(detailMapper.toEntity(detailDomain)).thenReturn(detailEntity);
        when(detailRepository.save(detailEntity)).thenReturn(detailEntity);
        when(detailMapper.toDomain(detailEntity)).thenReturn(detailDomain);

        InventoryDetail result = detailAdapter.save(detailDomain);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    @DisplayName("deleteByInventoryId should call repository")
    void deleteByInventoryId_ShouldCallRepository() {
        doNothing().when(detailRepository).deleteByInventoryId(1L);

        detailAdapter.deleteByInventoryId(1L);

        verify(detailRepository).deleteByInventoryId(1L);
    }
}
