package com.projectj.projectj_java.app.clients.application.service;

import com.projectj.projectj_java.app.clients.domain.exception.ClientException;
import com.projectj.projectj_java.app.clients.domain.model.Client;
import com.projectj.projectj_java.app.clients.domain.port.out.ClientRepositoryPort;
import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.domain.port.out.PasswordHasherPort;
import com.projectj.projectj_java.app.users.domain.port.out.RoleRepositoryPort;
import com.projectj.projectj_java.app.users.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepositoryPort clientRepositoryPort;

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private RoleRepositoryPort roleRepositoryPort;

    @Mock
    private PasswordHasherPort passwordHasherPort;

    @InjectMocks
    private ClientService clientService;

    private Client client1;
    private Client client2;
    private Role clientRole;
    private User createdUser;

    @BeforeEach
    void setUp() {
        clientRole = Role.builder()
                .id(1L)
                .name("CLIENT")
                .build();

        createdUser = User.builder()
                .id(10L)
                .name("John Doe")
                .email("john@example.com")
                .password("hashedPassword")
                .status(1)
                .build();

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

    // ---- getAll ----

    @Test
    @DisplayName("Should return all clients from repository")
    void getAll_Successful() {
        when(clientRepositoryPort.findAll()).thenReturn(Arrays.asList(client1, client2));

        List<Client> result = clientService.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(clientRepositoryPort, times(1)).findAll();
    }

    @Test
    @DisplayName("Should throw ClientException when getAll fails")
    void getAll_ThrowsException() {
        when(clientRepositoryPort.findAll()).thenThrow(new RuntimeException("DB Error"));

        ClientException ex = assertThrows(ClientException.class, () -> clientService.getAll());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.getStatus());
        assertTrue(ex.getMessage().toLowerCase().contains("unexpected error"));
    }

    // ---- getById ----

    @Test
    @DisplayName("Should return client by ID")
    void getById_Successful() {
        when(clientRepositoryPort.findById(1L)).thenReturn(Optional.of(client1));

        Client result = clientService.getById(1L);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(clientRepositoryPort, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ClientException when client not found")
    void getById_NotFound() {
        when(clientRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        ClientException ex = assertThrows(ClientException.class, () -> clientService.getById(999L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertTrue(ex.getMessage().toLowerCase().contains("not found"));
    }

    // ---- create ----

    @Test
    @DisplayName("Should create client successfully with auto-created user")
    void create_Successful() {
        Client newClient = Client.builder()
                .name("Alice Brown")
                .email("alice@example.com")
                .document("11223344")
                .phone("555-9999")
                .address("789 Pine Ave")
                .build();

        when(clientRepositoryPort.existsByEmail("alice@example.com")).thenReturn(false);
        when(userRepositoryPort.existsByEmail("alice@example.com")).thenReturn(false);
        when(clientRepositoryPort.existsByDocument("11223344")).thenReturn(false);
        when(roleRepositoryPort.findByName("CLIENT")).thenReturn(Optional.of(clientRole));
        when(passwordHasherPort.hash("tempPass123")).thenReturn("hashedTempPass");
        when(userRepositoryPort.save(any(User.class))).thenReturn(createdUser);
        when(clientRepositoryPort.save(any(Client.class))).thenAnswer(inv -> {
            Client saved = inv.getArgument(0);
            saved.setId(3L);
            return saved;
        });

        Client result = clientService.create(newClient, "tempPass123");

        assertNotNull(result);
        assertEquals(10L, result.getUserId());
        assertEquals(1, result.getStatus());
        verify(userRepositoryPort, times(1)).save(any(User.class));
        verify(clientRepositoryPort, times(1)).save(any(Client.class));
        verify(passwordHasherPort, times(1)).hash("tempPass123");
    }

    @Test
    @DisplayName("Should throw exception when client email already exists in clients table")
    void create_EmailExistsInClients() {
        Client newClient = Client.builder()
                .name("John Doe")
                .email("john@example.com")
                .build();

        when(clientRepositoryPort.existsByEmail("john@example.com")).thenReturn(true);

        ClientException ex = assertThrows(ClientException.class,
                () -> clientService.create(newClient, "tempPass"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().toLowerCase().contains("email"));
        verify(clientRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when email already exists in users table")
    void create_EmailExistsInUsers() {
        Client newClient = Client.builder()
                .name("John Doe")
                .email("john@example.com")
                .build();

        when(clientRepositoryPort.existsByEmail("john@example.com")).thenReturn(false);
        when(userRepositoryPort.existsByEmail("john@example.com")).thenReturn(true);

        ClientException ex = assertThrows(ClientException.class,
                () -> clientService.create(newClient, "tempPass"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().toLowerCase().contains("email"));
        verify(clientRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when document already exists")
    void create_DocumentAlreadyExists() {
        Client newClient = Client.builder()
                .name("Alice Brown")
                .email("alice@example.com")
                .document("12345678")
                .build();

        when(clientRepositoryPort.existsByEmail("alice@example.com")).thenReturn(false);
        when(userRepositoryPort.existsByEmail("alice@example.com")).thenReturn(false);
        when(clientRepositoryPort.existsByDocument("12345678")).thenReturn(true);

        ClientException ex = assertThrows(ClientException.class,
                () -> clientService.create(newClient, "tempPass"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().toLowerCase().contains("document"));
        verify(clientRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when CLIENT role not found")
    void create_ClientRoleNotFound() {
        Client newClient = Client.builder()
                .name("Alice Brown")
                .email("alice@example.com")
                .document("11223344")
                .build();

        when(clientRepositoryPort.existsByEmail("alice@example.com")).thenReturn(false);
        when(userRepositoryPort.existsByEmail("alice@example.com")).thenReturn(false);
        when(clientRepositoryPort.existsByDocument("11223344")).thenReturn(false);
        when(roleRepositoryPort.findByName("CLIENT")).thenReturn(Optional.empty());

        ClientException ex = assertThrows(ClientException.class,
                () -> clientService.create(newClient, "tempPass"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.getStatus());
        assertTrue(ex.getMessage().toLowerCase().contains("role"));
        verify(clientRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should create client without document validation when document is null")
    void create_WithoutDocument_Successful() {
        Client newClient = Client.builder()
                .name("Alice Brown")
                .email("alice@example.com")
                .document(null) // No document
                .phone("555-9999")
                .address("789 Pine Ave")
                .build();

        when(clientRepositoryPort.existsByEmail("alice@example.com")).thenReturn(false);
        when(userRepositoryPort.existsByEmail("alice@example.com")).thenReturn(false);
        when(roleRepositoryPort.findByName("CLIENT")).thenReturn(Optional.of(clientRole));
        when(passwordHasherPort.hash("tempPass123")).thenReturn("hashedTempPass");
        when(userRepositoryPort.save(any(User.class))).thenReturn(createdUser);
        when(clientRepositoryPort.save(any(Client.class))).thenReturn(newClient);

        Client result = clientService.create(newClient, "tempPass123");

        assertNotNull(result);
        verify(clientRepositoryPort, never()).existsByDocument(any());
    }

    // ---- update ----

    @Test
    @DisplayName("Should update client successfully")
    void update_Successful() {
        Client updateData = Client.builder()
                .name("John Updated")
                .phone("555-0000")
                .build();

        when(clientRepositoryPort.findById(1L)).thenReturn(Optional.of(client1));
        when(clientRepositoryPort.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client result = clientService.update(1L, updateData);

        assertNotNull(result);
        assertEquals("John Updated", result.getName());
        assertEquals("555-0000", result.getPhone());
        verify(clientRepositoryPort, times(1)).findById(1L);
        verify(clientRepositoryPort, times(1)).save(any(Client.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent client")
    void update_NotFound() {
        Client updateData = Client.builder().name("Test").build();
        when(clientRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        ClientException ex = assertThrows(ClientException.class,
                () -> clientService.update(999L, updateData));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(clientRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when updating with duplicate email")
    void update_EmailAlreadyExists() {
        Client updateData = Client.builder()
                .email("jane@example.com") // client2's email
                .build();

        when(clientRepositoryPort.findById(1L)).thenReturn(Optional.of(client1));
        when(clientRepositoryPort.existsByEmailAndIdNot("jane@example.com", 1L)).thenReturn(true);

        ClientException ex = assertThrows(ClientException.class,
                () -> clientService.update(1L, updateData));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().toLowerCase().contains("email"));
        verify(clientRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when updating with duplicate document")
    void update_DocumentAlreadyExists() {
        Client updateData = Client.builder()
                .document("87654321") // client2's document
                .build();

        when(clientRepositoryPort.findById(1L)).thenReturn(Optional.of(client1));
        when(clientRepositoryPort.existsByDocumentAndIdNot("87654321", 1L)).thenReturn(true);

        ClientException ex = assertThrows(ClientException.class,
                () -> clientService.update(1L, updateData));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().toLowerCase().contains("document"));
        verify(clientRepositoryPort, never()).save(any());
    }

    // ---- delete ----

    @Test
    @DisplayName("Should delete client successfully")
    void delete_Successful() {
        when(clientRepositoryPort.findById(1L)).thenReturn(Optional.of(client1));
        doNothing().when(clientRepositoryPort).deleteById(1L);

        clientService.delete(1L);

        verify(clientRepositoryPort, times(1)).findById(1L);
        verify(clientRepositoryPort, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent client")
    void delete_NotFound() {
        when(clientRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        ClientException ex = assertThrows(ClientException.class, () -> clientService.delete(999L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(clientRepositoryPort, never()).deleteById(anyLong());
    }

    // ---- updateStatus ----

    @Test
    @DisplayName("Should update client status successfully")
    void updateStatus_Successful() {
        when(clientRepositoryPort.findById(1L)).thenReturn(Optional.of(client1));
        when(clientRepositoryPort.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client result = clientService.updateStatus(1L, 0);

        assertNotNull(result);
        assertEquals(0, result.getStatus());
        verify(clientRepositoryPort, times(1)).findById(1L);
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
}
