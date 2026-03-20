package com.projectj.projectj_java.app.clients.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.clients.domain.model.Client;
import com.projectj.projectj_java.app.clients.infrastructure.persistence.entity.ClientEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClientPersistenceMapperTest {

    private final ClientPersistenceMapper mapper = Mappers.getMapper(ClientPersistenceMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        ClientEntity entity = ClientEntity.builder()
                .id(1L)
                .userId(10L)
                .name("John Doe")
                .email("john@example.com")
                .document("12345678")
                .phone("555-1234")
                .address("123 Main St")
                .status(1)
                .build();

        Client domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getUserId(), domain.getUserId());
        assertEquals(entity.getName(), domain.getName());
        assertEquals(entity.getEmail(), domain.getEmail());
        assertEquals(entity.getDocument(), domain.getDocument());
        assertEquals(entity.getPhone(), domain.getPhone());
        assertEquals(entity.getAddress(), domain.getAddress());
        assertEquals(entity.getStatus(), domain.getStatus());
    }

    @Test
    void toEntity_ShouldMapCorrectly() {
        Client domain = Client.builder()
                .id(1L)
                .userId(10L)
                .name("John Doe")
                .email("john@example.com")
                .document("12345678")
                .phone("555-1234")
                .address("123 Main St")
                .status(1)
                .build();

        ClientEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getUserId(), entity.getUserId());
        assertEquals(domain.getName(), entity.getName());
        assertEquals(domain.getEmail(), entity.getEmail());
        assertEquals(domain.getDocument(), entity.getDocument());
        assertEquals(domain.getPhone(), entity.getPhone());
        assertEquals(domain.getAddress(), entity.getAddress());
        assertEquals(domain.getStatus(), entity.getStatus());
    }

    @Test
    void toDomain_ShouldReturnNull_WhenEntityIsNull() {
        Client result = mapper.toDomain((ClientEntity) null);
        assertNull(result);
    }

    @Test
    void toDomainList_ShouldMapAll() {
        ClientEntity e1 = ClientEntity.builder().id(1L).name("John Doe").status(1).build();
        ClientEntity e2 = ClientEntity.builder().id(2L).name("Jane Smith").status(1).build();

        List<Client> result = mapper.toDomainList(Arrays.asList(e1, e2));

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Smith", result.get(1).getName());
    }
}
