package com.projectj.projectj_java.app.categories.api.mapper;

import com.projectj.projectj_java.app.categories.api.dto.request.CategoryRequest;
import com.projectj.projectj_java.app.categories.api.dto.request.UpdateCategoryRequest;
import com.projectj.projectj_java.app.categories.api.dto.response.CategoryResponse;
import com.projectj.projectj_java.app.categories.domain.model.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CategoryApiMapperTest {

    private final CategoryApiMapper mapper = Mappers.getMapper(CategoryApiMapper.class);

    @Test
    @DisplayName("Should map Category domain to CategoryResponse")
    void toResponse_Successful() {
        Category category = Category.builder()
                .id(1L)
                .name("Electronics")
                .description("Electronic devices")
                .status(1)
                .build();

        CategoryResponse response = mapper.toResponse(category);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Electronics", response.getName());
        assertEquals("Electronic devices", response.getDescription());
        assertEquals(1, response.getStatus());
    }

    @Test
    @DisplayName("Should map list of categories to list of responses")
    void toResponseList_Successful() {
        Category c1 = Category.builder().id(1L).name("Electronics").build();
        Category c2 = Category.builder().id(2L).name("Clothing").build();

        List<CategoryResponse> responses = mapper.toResponseList(Arrays.asList(c1, c2));

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).getId());
        assertEquals(2L, responses.get(1).getId());
    }

    @Test
    @DisplayName("Should map CategoryRequest to Category domain")
    void toDomain_FromRequest_Successful() {
        CategoryRequest request = new CategoryRequest("Furniture", "Home furniture", 1);

        Category domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertEquals("Furniture", domain.getName());
        assertEquals("Home furniture", domain.getDescription());
        assertEquals(1, domain.getStatus());
    }

    @Test
    @DisplayName("Should map UpdateCategoryRequest to Category domain")
    void toDomain_FromUpdateRequest_Successful() {
        UpdateCategoryRequest request = new UpdateCategoryRequest("Furniture Updated", "Updated desc", 0);

        Category domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertEquals("Furniture Updated", domain.getName());
        assertEquals("Updated desc", domain.getDescription());
        assertEquals(0, domain.getStatus());
    }

    @Test
    @DisplayName("Should return null when mapping null Category")
    void toResponse_Null_ReturnsNull() {
        CategoryResponse response = mapper.toResponse((Category) null);
        assertNull(response);
    }
}
