package com.projectj.projectj_java.app.clients.api.mapper;

import com.projectj.projectj_java.app.clients.api.dto.request.ClientRequest;
import com.projectj.projectj_java.app.clients.api.dto.request.UpdateClientRequest;
import com.projectj.projectj_java.app.clients.api.dto.response.ClientResponse;
import com.projectj.projectj_java.app.clients.domain.model.Client;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClientApiMapperTest {

    private final ClientApiMapper mapper = Mappers.getMapper(ClientApiMapper.class);

    @Test
    @DisplayName("Should map Client domain to ClientResponse")
    void toResponse_Successful() {
        Client client = Client.builder()
                .id(1L)
                .userId(10L)
                .name("John Doe")
                .email("john@example.com")
                .document("12345678")
                .phone("555-1234")
                .address("123 Main St")
                .status(1)
                .build();

        ClientResponse response = mapper.toResponse(client);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(10L, response.userId());
        assertEquals("John Doe", response.name());
        assertEquals("john@example.com", response.email());
        assertEquals("12345678", response.document());
        assertEquals("555-1234", response.phone());
        assertEquals("123 Main St", response.address());
        assertEquals(1, response.status());
    }

    @Test
    @DisplayName("Should map list of clients to list of responses")
    void toResponseList_Successful() {
        Client c1 = Client.builder().id(1L).name("John Doe").status(1).build();
        Client c2 = Client.builder().id(2L).name("Jane Smith").status(1).build();

        List<ClientResponse> responses = mapper.toResponseList(Arrays.asList(c1, c2));

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).id());
        assertEquals(2L, responses.get(1).id());
    }

    @Test
    @DisplayName("Should map ClientRequest to Client domain (ignoring id, userId, status, timestamps, user)")
    void toDomain_FromRequest_Successful() {
        ClientRequest request = new ClientRequest(
                "Alice Brown",
                "alice@example.com",
                "87654321",
                "555-9999",
                "789 Pine Ave",
                "TempPass123"
        );

        Client domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertEquals("Alice Brown", domain.getName());
        assertEquals("alice@example.com", domain.getEmail());
        assertEquals("87654321", domain.getDocument());
        assertEquals("555-9999", domain.getPhone());
        assertEquals("789 Pine Ave", domain.getAddress());
        // ignored fields should be null
        assertNull(domain.getId());
        assertNull(domain.getUserId());
        assertNull(domain.getStatus());
    }

    @Test
    @DisplayName("Should map UpdateClientRequest to Client domain")
    void toDomain_FromUpdateRequest_Successful() {
        UpdateClientRequest request = new UpdateClientRequest();
        request.setName("Alice Updated");
        request.setEmail("alice.updated@example.com");
        request.setPhone("555-0000");
        request.setStatus(0);

        Client domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertEquals("Alice Updated", domain.getName());
        assertEquals("alice.updated@example.com", domain.getEmail());
        assertEquals("555-0000", domain.getPhone());
        assertEquals(0, domain.getStatus());
        assertNull(domain.getId());
        assertNull(domain.getUserId());
    }

    @Test
    @DisplayName("Should return null when mapping null Client")
    void toResponse_Null_ReturnsNull() {
        ClientResponse response = mapper.toResponse((Client) null);
        assertNull(response);
    }
}
