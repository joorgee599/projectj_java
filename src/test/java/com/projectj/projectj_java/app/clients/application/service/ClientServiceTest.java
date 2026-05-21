package com.projectj.projectj_java.app.clients.application.service;

import com.projectj.projectj_java.app.clients.domain.exception.ClientException;
import com.projectj.projectj_java.app.clients.domain.model.Client;
import com.projectj.projectj_java.app.clients.domain.port.out.ClientRepositoryPort;
import com.projectj.projectj_java.app.clients.domain.port.out.ClientUserPort;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepositoryPort clientRepositoryPort;

    @Mock
    private ClientUserPort clientUserPort;

    @InjectMocks
    private ClientService clientService;

    private Client client1;
    private Client client2;

    @BeforeEach
    void setUp() {
        client1 = Client.builder()
                .id(1L)
                .userId(10L)
                .name("John Doe")
                .email("john@example.com")
                .document("12345678")
                .phone("555-1234")
                .address("123 Main St")
                .status(1)
                .build();

        client2 = Client.builder()
                .id(2L)
                .userId(11L)
                .name("Jane Smith")
                .email("jane@example.com")
                .document("87654321")
                .phone("555-5678")
                .address("456 Elm St")
                .status(1)
                .build();
    }

    @Test
    @DisplayName("Should return paginated clients from repository")
    void getAll_Successful() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(clientRepositoryPort.findAll(pageable)).thenReturn(new PageImpl<>(Arrays.asList(client1, client2), pageable, 2));

        Page<Client> result = clientService.getAll(pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        verify(clientRepositoryPort, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should create client successfully with linked user")
    void create_Successful() {
        Client newClient = Client.builder()
                .name("Alice Brown")
                .email("alice@example.com")
                .document("11223344")
                .phone("555-9999")
                .address("789 Pine Ave")
                .build();

        when(clientRepositoryPort.existsByEmail("alice@example.com")).thenReturn(false);
        when(clientUserPort.existsByEmail("alice@example.com")).thenReturn(false);
        when(clientRepositoryPort.existsByDocument("11223344")).thenReturn(false);
        when(clientUserPort.createClientUser("Alice Brown", "alice@example.com", "tempPass123")).thenReturn(10L);
        when(clientRepositoryPort.save(any(Client.class))).thenAnswer(inv -> {
            Client saved = inv.getArgument(0);
            saved.setId(3L);
            return saved;
        });

        Client result = clientService.create(newClient, "tempPass123");

        assertNotNull(result);
        assertEquals(10L, result.getUserId());
        assertEquals(1, result.getStatus());
        verify(clientUserPort, times(1)).createClientUser("Alice Brown", "alice@example.com", "tempPass123");
        verify(clientRepositoryPort, times(1)).save(any(Client.class));
    }

    @Test
    @DisplayName("Should throw exception when client email already exists in users table")
    void create_EmailExistsInUsers() {
        Client newClient = Client.builder()
                .name("John Doe")
                .email("john@example.com")
                .build();

        when(clientRepositoryPort.existsByEmail("john@example.com")).thenReturn(false);
        when(clientUserPort.existsByEmail("john@example.com")).thenReturn(true);

        ClientException ex = assertThrows(ClientException.class,
                () -> clientService.create(newClient, "tempPass"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(clientRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should update client and linked user when email changes")
    void update_Successful() {
        Client updateData = Client.builder()
                .name("John Updated")
                .email("updated@example.com")
                .phone("555-0000")
                .build();

        when(clientRepositoryPort.findById(1L)).thenReturn(Optional.of(client1));
        when(clientRepositoryPort.existsByEmailAndIdNot("updated@example.com", 1L)).thenReturn(false);
        when(clientRepositoryPort.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client result = clientService.update(1L, updateData);

        assertNotNull(result);
        assertEquals("John Updated", result.getName());
        assertEquals("updated@example.com", result.getEmail());
        verify(clientUserPort, times(1)).updateClientUser(10L, "John Updated", "updated@example.com");
        verify(clientRepositoryPort, times(1)).save(any(Client.class));
    }

    @Test
    @DisplayName("Should soft delete client and linked user")
    void delete_Successful() {
        when(clientRepositoryPort.findById(1L)).thenReturn(Optional.of(client1));
        doNothing().when(clientRepositoryPort).softDeleteById(1L);
        doNothing().when(clientUserPort).softDeleteClientUser(10L);

        clientService.delete(1L);

        verify(clientRepositoryPort, times(1)).softDeleteById(1L);
        verify(clientUserPort, times(1)).softDeleteClientUser(10L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent client")
    void delete_NotFound() {
        when(clientRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        ClientException ex = assertThrows(ClientException.class, () -> clientService.delete(999L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(clientRepositoryPort, never()).softDeleteById(anyLong());
    }

    @Test
    @DisplayName("Should update client and linked user status")
    void updateStatus_Successful() {
        when(clientRepositoryPort.findById(1L)).thenReturn(Optional.of(client1));
        when(clientRepositoryPort.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client result = clientService.updateStatus(1L, 0);

        assertNotNull(result);
        assertEquals(0, result.getStatus());
        verify(clientUserPort, times(1)).updateClientUserStatus(10L, 0);
        verify(clientRepositoryPort, times(1)).save(any(Client.class));
    }

    @Test
    @DisplayName("Should throw exception when updating status of non-existent client")
    void updateStatus_NotFound() {
        when(clientRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        ClientException ex = assertThrows(ClientException.class,
                () -> clientService.updateStatus(999L, 0));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(clientRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should return client when email exists")
    void getByEmail_Successful() {
        when(clientRepositoryPort.findByEmail("john@example.com")).thenReturn(Optional.of(client1));

        Client result = clientService.getByEmail("john@example.com");

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        verify(clientRepositoryPort, times(1)).findByEmail("john@example.com");
    }

    @Test
    @DisplayName("Should throw exception when email does not exist")
    void getByEmail_NotFound() {
        when(clientRepositoryPort.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        ClientException ex = assertThrows(ClientException.class,
                () -> clientService.getByEmail("notfound@example.com"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(clientRepositoryPort, times(1)).findByEmail("notfound@example.com");
    }
}
