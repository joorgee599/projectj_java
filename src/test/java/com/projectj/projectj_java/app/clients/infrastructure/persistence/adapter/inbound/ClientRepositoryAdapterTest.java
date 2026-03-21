package com.projectj.projectj_java.app.clients.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.clients.domain.model.Client;
import com.projectj.projectj_java.app.clients.infrastructure.persistence.entity.ClientEntity;
import com.projectj.projectj_java.app.clients.infrastructure.persistence.mapper.ClientPersistenceMapper;
import com.projectj.projectj_java.app.clients.infrastructure.persistence.repository.SpringDataClientRepository;
import org.junit.jupiter.api.BeforeEach;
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
class ClientRepositoryAdapterTest {

    @Mock
    private SpringDataClientRepository repository;

    @Mock
    private ClientPersistenceMapper mapper;

    @InjectMocks
    private ClientRepositoryAdapter adapter;

    private ClientEntity entity;
    private Client domain;

    @BeforeEach
    void setUp() {
        entity = ClientEntity.builder()
                .id(1L)
                .userId(10L)
                .name("John Doe")
                .email("john@example.com")
                .document("12345678")
                .phone("555-1234")
                .status(1)
                .build();

        domain = Client.builder()
                .id(1L)
                .userId(10L)
                .name("John Doe")
                .email("john@example.com")
                .document("12345678")
                .phone("555-1234")
                .status(1)
                .build();
    }

    @Test
    void findAll_ShouldReturnList() {
        when(repository.findAll()).thenReturn(Arrays.asList(entity));
        when(mapper.toDomainList(anyList())).thenReturn(Arrays.asList(domain));

        List<Client> result = adapter.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void findById_ShouldReturnClient() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Client> result = adapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getName());
    }

    @Test
    void findById_ShouldReturnEmpty_WhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        Optional<Client> result = adapter.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void save_ShouldReturnSavedClient() {
        when(mapper.toEntity(domain)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(domain);

        Client result = adapter.save(domain);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(repository, times(1)).save(entity);
    }

    @Test
    void deleteById_ShouldDeleteClient() {
        doNothing().when(repository).deleteById(1L);

        adapter.deleteById(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void existsByEmail_ShouldReturnTrue() {
        when(repository.existsByEmail("john@example.com")).thenReturn(true);

        assertTrue(adapter.existsByEmail("john@example.com"));
    }

    @Test
    void existsByDocument_ShouldReturnTrue() {
        when(repository.existsByDocument("12345678")).thenReturn(true);

        assertTrue(adapter.existsByDocument("12345678"));
    }

    @Test
    void existsByEmailAndIdNot_ShouldReturnFalse() {
        when(repository.existsByEmailAndIdNot("john@example.com", 1L)).thenReturn(false);

        assertFalse(adapter.existsByEmailAndIdNot("john@example.com", 1L));
    }

    @Test
    void existsByDocumentAndIdNot_ShouldReturnFalse() {
        when(repository.existsByDocumentAndIdNot("12345678", 1L)).thenReturn(false);

        assertFalse(adapter.existsByDocumentAndIdNot("12345678", 1L));
    }
}
