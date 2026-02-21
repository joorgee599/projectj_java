package com.projectj.projectj_java.app.brands.application.service;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.projectj.projectj_java.app.brands.domain.port.out.BrandRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    @DisplayName("Should return all brands")
    void execute_Successful() {
        when(repositoryPort.findAll()).thenReturn(Arrays.asList(brand1));
        
        List<Brand> result = brandService.execute();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repositoryPort, times(1)).findAll();
    }

    @Test
    @DisplayName("Should find brand by ID")
    void executeById_Successful() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(brand1));
        
        Optional<Brand> result = brandService.executeById(1L);
        
        assertTrue(result.isPresent());
        assertEquals("Samsung", result.get().getName());
    }
}
