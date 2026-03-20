package com.projectj.projectj_java.app.brands.api.mapper;

import com.projectj.projectj_java.app.brands.api.dto.request.BrandRequest;
import com.projectj.projectj_java.app.brands.api.dto.request.UpdateBrandRequest;
import com.projectj.projectj_java.app.brands.api.dto.response.BrandResponse;
import com.projectj.projectj_java.app.brands.domain.model.Brand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BrandApiMapperTest {

    private final BrandApiMapper mapper = Mappers.getMapper(BrandApiMapper.class);

    @Test
    @DisplayName("Should map Brand domain to BrandResponse")
    void toResponse_Successful() {
        Brand brand = Brand.builder()
                .id(1L)
                .name("Nike")
                .description("Sports brand")
                .status(1)
                .build();

        BrandResponse response = mapper.toResponse(brand);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Nike", response.getName());
        assertEquals("Sports brand", response.getDescription());
        assertEquals(1, response.getStatus());
    }

    @Test
    @DisplayName("Should map list of brands to list of responses")
    void toResponseList_Successful() {
        Brand b1 = Brand.builder().id(1L).name("Nike").build();
        Brand b2 = Brand.builder().id(2L).name("Adidas").build();

        List<BrandResponse> responses = mapper.toResponseList(Arrays.asList(b1, b2));

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).getId());
        assertEquals(2L, responses.get(1).getId());
    }

    @Test
    @DisplayName("Should map BrandRequest to Brand domain")
    void toDomain_FromRequest_Successful() {
        BrandRequest request = new BrandRequest("Puma", "Athletic brand", 1);

        Brand domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertEquals("Puma", domain.getName());
        assertEquals("Athletic brand", domain.getDescription());
        assertEquals(1, domain.getStatus());
    }

    @Test
    @DisplayName("Should map UpdateBrandRequest to Brand domain")
    void toDomain_FromUpdateRequest_Successful() {
        UpdateBrandRequest request = new UpdateBrandRequest("Puma Updated", "Updated desc", 0);

        Brand domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertEquals("Puma Updated", domain.getName());
        assertEquals("Updated desc", domain.getDescription());
        assertEquals(0, domain.getStatus());
    }

    @Test
    @DisplayName("Should return null when mapping null Brand")
    void toResponse_Null_ReturnsNull() {
        BrandResponse response = mapper.toResponse((Brand) null);
        assertNull(response);
    }
}
