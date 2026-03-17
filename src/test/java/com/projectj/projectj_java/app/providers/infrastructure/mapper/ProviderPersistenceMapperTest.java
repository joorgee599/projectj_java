package com.projectj.projectj_java.app.providers.infrastructure.mapper;

import com.projectj.projectj_java.app.providers.domain.model.Provider;
import com.projectj.projectj_java.app.providers.infrastructure.entity.ProviderEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class ProviderPersistenceMapperTest {

    private final ProviderPersistenceMapper mapper = Mappers.getMapper(ProviderPersistenceMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        ProviderEntity entity = ProviderEntity.builder()
                .id(1L)
                .name("Acme Corporation")
                .contactName("John Doe")
                .email("contact@acme.com")
                .phone("1234567890")
                .address("123 Main St")
                .description("Test description")
                .status(1)
                .build();

        Provider domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getName(), domain.getName());
        assertEquals(entity.getContactName(), domain.getContactName());
        assertEquals(entity.getEmail(), domain.getEmail());
        assertEquals(entity.getPhone(), domain.getPhone());
        assertEquals(entity.getAddress(), domain.getAddress());
        assertEquals(entity.getDescription(), domain.getDescription());
        assertEquals(entity.getStatus(), domain.getStatus());
    }

    @Test
    void toEntity_ShouldMapCorrectly() {
        Provider domain = Provider.builder()
                .id(1L)
                .name("Acme Corporation")
                .contactName("John Doe")
                .email("contact@acme.com")
                .phone("1234567890")
                .address("123 Main St")
                .description("Test description")
                .status(1)
                .build();

        ProviderEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getName(), entity.getName());
        assertEquals(domain.getContactName(), entity.getContactName());
        assertEquals(domain.getEmail(), entity.getEmail());
        assertEquals(domain.getPhone(), entity.getPhone());
        assertEquals(domain.getAddress(), entity.getAddress());
        assertEquals(domain.getDescription(), entity.getDescription());
        assertEquals(domain.getStatus(), entity.getStatus());
    }

    @Test
    void toDomain_ShouldHandleNull() {
        assertNull(mapper.toDomain(null));
    }

    @Test
    void toEntity_ShouldHandleNull() {
        assertNull(mapper.toEntity(null));
    }
}
