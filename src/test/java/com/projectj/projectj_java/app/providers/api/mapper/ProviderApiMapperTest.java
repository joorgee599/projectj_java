package com.projectj.projectj_java.app.providers.api.mapper;

import com.projectj.projectj_java.app.providers.api.dto.request.ProviderRequest;
import com.projectj.projectj_java.app.providers.api.dto.request.UpdateProviderRequest;
import com.projectj.projectj_java.app.providers.api.dto.response.ProviderResponse;
import com.projectj.projectj_java.app.providers.domain.model.Provider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProviderApiMapperTest {

    private final ProviderApiMapper mapper = Mappers.getMapper(ProviderApiMapper.class);

    @Test
    @DisplayName("Should map Provider domain to ProviderResponse")
    void toResponse_Successful() {
        Provider provider = Provider.builder()
                .id(1L)
                .name("Acme Corp")
                .contactName("John Smith")
                .email("john@acme.com")
                .phone("555-1234")
                .address("123 Main St")
                .description("Leading supplier")
                .status(1)
                .build();

        ProviderResponse response = mapper.toResponse(provider);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Acme Corp", response.getName());
        assertEquals("John Smith", response.getContactName());
        assertEquals("john@acme.com", response.getEmail());
        assertEquals("555-1234", response.getPhone());
        assertEquals("123 Main St", response.getAddress());
        assertEquals("Leading supplier", response.getDescription());
        assertEquals(1, response.getStatus());
    }

    @Test
    @DisplayName("Should map list of providers to list of responses")
    void toResponseList_Successful() {
        Provider p1 = Provider.builder().id(1L).name("Acme").build();
        Provider p2 = Provider.builder().id(2L).name("Globex").build();

        List<ProviderResponse> responses = mapper.toResponseList(Arrays.asList(p1, p2));

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).getId());
        assertEquals(2L, responses.get(1).getId());
    }

    @Test
    @DisplayName("Should map ProviderRequest to Provider domain")
    void toDomain_FromRequest_Successful() {
        ProviderRequest request = ProviderRequest.builder()
                .name("New Supplier")
                .contactName("Jane Doe")
                .email("jane@supplier.com")
                .phone("555-9999")
                .address("456 Commerce Ave")
                .build();

        Provider domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertEquals("New Supplier", domain.getName());
        assertEquals("Jane Doe", domain.getContactName());
        assertEquals("jane@supplier.com", domain.getEmail());
        assertEquals("555-9999", domain.getPhone());
    }

    @Test
    @DisplayName("Should map UpdateProviderRequest to Provider domain")
    void toDomain_FromUpdateRequest_Successful() {
        UpdateProviderRequest request = UpdateProviderRequest.builder()
                .name("Updated Supplier")
                .email("updated@supplier.com")
                .phone("555-0000")
                .build();

        Provider domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertEquals("Updated Supplier", domain.getName());
        assertEquals("updated@supplier.com", domain.getEmail());
        assertEquals("555-0000", domain.getPhone());
    }

    @Test
    @DisplayName("Should return null when mapping null Provider")
    void toResponse_Null_ReturnsNull() {
        ProviderResponse response = mapper.toResponse((Provider) null);
        assertNull(response);
    }
}
