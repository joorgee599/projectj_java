package com.projectj.projectj_java.app.providers.application.service;

import com.projectj.projectj_java.app.providers.domain.exception.ProviderException;
import com.projectj.projectj_java.app.providers.domain.model.Provider;
import com.projectj.projectj_java.app.providers.domain.port.out.ProviderRepositoryPort;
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

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderServiceTest {

    @Mock
    private ProviderRepositoryPort repositoryPort;

    @InjectMocks
    private ProviderService providerService;

    private Provider provider1;

    @BeforeEach
    void setUp() {
        provider1 = Provider.builder()
                .id(1L)
                .name("Acme Corporation")
                .contactName("John Doe")
                .email("contact@acme.com")
                .phone("1234567890")
                .address("123 Main St")
                .status(1)
                .build();
    }

    @Test
    @DisplayName("Should return paginated providers")
    void getAll_Successful() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(repositoryPort.findAll(pageable)).thenReturn(new PageImpl<>(Collections.singletonList(provider1), pageable, 1));

        Page<Provider> result = providerService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(repositoryPort, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should return active providers without pagination")
    void getAllActive_Successful() {
        when(repositoryPort.findAllActive()).thenReturn(Collections.singletonList(provider1));

        List<Provider> result = providerService.getAllActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repositoryPort, times(1)).findAllActive();
    }

    @Test
    @DisplayName("Should return provider by ID")
    void getById_Successful() {
        // Arrange
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(provider1));

        // Act
        Provider result = providerService.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Acme Corporation", result.getName());
        verify(repositoryPort, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when provider not found")
    void getById_NotFound() {
        // Arrange
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ProviderException.class, () -> providerService.getById(999L));
        verify(repositoryPort, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should create provider successfully")
    void create_Successful() {
        Provider newProvider = Provider.builder()
                .name("New Provider")
                .email("new@provider.com")
                .phone("9876543210")
                .build();
        
        when(repositoryPort.existsByEmail("new@provider.com")).thenReturn(false);
        when(repositoryPort.save(any(Provider.class))).thenReturn(newProvider);

        Provider result = providerService.create(newProvider);

        assertNotNull(result);
        assertEquals(1, newProvider.getStatus());
        verify(repositoryPort, times(1)).existsByEmail("new@provider.com");
        verify(repositoryPort, times(1)).save(any(Provider.class));
    }

    @Test
    @DisplayName("Should throw exception when creating provider with duplicate email")
    void create_DuplicateEmail() {
        // Arrange
        Provider newProvider = Provider.builder()
                .name("New Provider")
                .email("contact@acme.com")
                .phone("9876543210")
                .build();
        
        when(repositoryPort.existsByEmail("contact@acme.com")).thenReturn(true);

        // Act & Assert
        assertThrows(ProviderException.class, () -> providerService.create(newProvider));
        verify(repositoryPort, times(1)).existsByEmail("contact@acme.com");
        verify(repositoryPort, never()).save(any(Provider.class));
    }

    @Test
    @DisplayName("Should update provider successfully")
    void update_Successful() {
        // Arrange
        Provider updateData = Provider.builder()
                .name("Updated Provider")
                .email("updated@provider.com")
                .build();
        
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(provider1));
        when(repositoryPort.existsByEmailAndIdNot("updated@provider.com", 1L)).thenReturn(false);
        when(repositoryPort.save(any(Provider.class))).thenReturn(provider1);

        // Act
        Provider result = providerService.update(1L, updateData);

        // Assert
        assertNotNull(result);
        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).save(any(Provider.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent provider")
    void update_NotFound() {
        // Arrange
        Provider updateData = Provider.builder()
                .name("Updated Provider")
                .build();
        
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ProviderException.class, () -> providerService.update(999L, updateData));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).save(any(Provider.class));
    }

    @Test
    @DisplayName("Should delete provider successfully")
    void delete_Successful() {
        // Arrange
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(provider1));
        doNothing().when(repositoryPort).deleteById(1L);

        // Act
        providerService.delete(1L);

        // Assert
        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent provider")
    void delete_NotFound() {
        // Arrange
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ProviderException.class, () -> providerService.delete(999L));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should return providers by IDs")
    void getAllByIds_Successful() {
        // Arrange
        List<Long> ids = List.of(1L);
        when(repositoryPort.findAllById(ids)).thenReturn(Collections.singletonList(provider1));

        // Act
        List<Provider> result = providerService.getAllByIds(ids);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repositoryPort, times(1)).findAllById(ids);
    }

    @Test
    @DisplayName("Should update provider status successfully")
    void updateStatus_Successful() {
        // Arrange
        Provider providerToUpdate = Provider.builder()
                .id(1L)
                .name("Acme Corporation")
                .email("contact@acme.com")
                .phone("1234567890")
                .status(1)
                .build();
        
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(providerToUpdate));
        when(repositoryPort.save(any(Provider.class))).thenAnswer(invocation -> {
            Provider saved = invocation.getArgument(0);
            return saved;
        });

        // Act
        Provider result = providerService.updateStatus(1L, 0);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getStatus());
        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).save(any(Provider.class));
    }

    @Test
    @DisplayName("Should throw exception when updating status of non-existent provider")
    void updateStatus_NotFound() {
        // Arrange
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ProviderException.class, () -> providerService.updateStatus(999L, 0));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).save(any(Provider.class));
    }
}
