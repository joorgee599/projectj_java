package com.projectj.projectj_java.app.brands.application.service;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.projectj.projectj_java.app.brands.domain.port.out.BrandRepositoryPort;
import com.projectj.projectj_java.app.brands.domain.exception.BrandException;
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
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BrandServiceTest {

    @Mock
    private BrandRepositoryPort repositoryPort;

    @InjectMocks
    private BrandService brandService;

    private Brand brand1;

    @BeforeEach
    void setUp() {
        brand1 = Brand.builder()
                .id(1L)
                .name("Samsung")
                .build();
    }

    @Test
    @DisplayName("Should return paginated brands")
    void getAll_Successful() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(repositoryPort.findAll(pageable)).thenReturn(new PageImpl<>(List.of(brand1), pageable, 1));

        Page<Brand> result = brandService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Samsung", result.getContent().get(0).getName());
        verify(repositoryPort, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should return active brands without pagination")
    void getAllActive_Successful() {
        when(repositoryPort.findAllActive()).thenReturn(List.of(brand1));

        List<Brand> result = brandService.getAllActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Samsung", result.get(0).getName());
        verify(repositoryPort, times(1)).findAllActive();
    }

    @Test
    @DisplayName("Should find brand by ID")
    void getById_Successful() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(brand1));
        
        Brand result = brandService.getById(1L);
        
        assertNotNull(result);
        assertEquals("Samsung", result.getName());
        verify(repositoryPort, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when brand not found")
    void getById_NotFound() {
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> brandService.getById(999L));
        verify(repositoryPort, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should create brand successfully with default status 1")
    void create_Successful() {
        Brand newBrand = Brand.builder()
                .name("Apple")
                .description("Premium electronics")
                .build();

        when(repositoryPort.existsByName("Apple")).thenReturn(false);
        when(repositoryPort.save(any(Brand.class))).thenReturn(newBrand);

        Brand result = brandService.create(newBrand);

        assertNotNull(result);
        assertEquals(1, newBrand.getStatus());
        verify(repositoryPort).existsByName("Apple");
        verify(repositoryPort).save(any(Brand.class));
    }

    @Test
    @DisplayName("Should throw exception when creating brand with duplicate name")
    void create_DuplicateName_ThrowsException() {
        when(repositoryPort.existsByName("Samsung")).thenReturn(true);

        BrandException ex = assertThrows(BrandException.class, () -> brandService.create(brand1));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(repositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should update brand successfully")
    void update_Successful() {
        Brand updateData = Brand.builder()
                .name("Updated Samsung")
                .description("Updated description")
                .build();

        when(repositoryPort.findById(1L)).thenReturn(Optional.of(brand1));
        when(repositoryPort.existsByNameAndIdNot("Updated Samsung", 1L)).thenReturn(false);
        when(repositoryPort.save(any(Brand.class))).thenReturn(brand1);

        Brand result = brandService.update(1L, updateData);

        assertNotNull(result);
        verify(repositoryPort).findById(1L);
        verify(repositoryPort).existsByNameAndIdNot("Updated Samsung", 1L);
        verify(repositoryPort).save(any(Brand.class));
    }

    @Test
    @DisplayName("Should throw exception when updating to duplicate name")
    void update_DuplicateName_ThrowsException() {
        Brand updateData = Brand.builder().name("Sony").build();

        when(repositoryPort.findById(1L)).thenReturn(Optional.of(brand1));
        when(repositoryPort.existsByNameAndIdNot("Sony", 1L)).thenReturn(true);

        BrandException ex = assertThrows(BrandException.class, () -> brandService.update(1L, updateData));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(repositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent brand")
    void update_NotFound() {
        Brand updateData = Brand.builder()
                .name("Updated")
                .build();

        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BrandException.class, () -> brandService.update(999L, updateData));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).save(any(Brand.class));
    }

    @Test
    @DisplayName("Should delete brand successfully")
    void delete_Successful() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(brand1));
        doNothing().when(repositoryPort).deleteById(1L);

        brandService.delete(1L);

        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent brand")
    void delete_NotFound() {
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> brandService.delete(999L));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should get brands by IDs")
    void getAllByIds_Successful() {
        List<Long> ids = Arrays.asList(1L, 2L);
        when(repositoryPort.findAllById(ids)).thenReturn(Arrays.asList(brand1));

        List<Brand> result = brandService.getAllByIds(ids);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repositoryPort, times(1)).findAllById(ids);
    }

    @Test
    @DisplayName("Should update brand status successfully")
    void updateStatus_Successful() {
        // Arrange
        Brand brandToUpdate = Brand.builder()
                .id(1L)
                .name("Test Brand")
                .status(1)
                .build();
        
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(brandToUpdate));
        when(repositoryPort.save(any(Brand.class))).thenAnswer(invocation -> {
            Brand saved = invocation.getArgument(0);
            return saved;
        });

        // Act
        Brand result = brandService.updateStatus(1L, 0);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getStatus());
        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).save(any(Brand.class));
    }

    @Test
    @DisplayName("Should throw exception when updating status of non-existent brand")
    void updateStatus_NotFound() {
        // Arrange
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BrandException.class, () -> brandService.updateStatus(999L, 0));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).save(any(Brand.class));
    }
}
