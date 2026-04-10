package com.projectj.projectj_java.app.products.api.mapper;

import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.domain.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductApiMapperTest {

    private final ProductApiMapper mapper = Mappers.getMapper(ProductApiMapper.class);

    @Test
    @DisplayName("Should map Product domain model to ProductResponse")
    void toResponse_Successful() {
        Product product = Product.builder()
                .id(1L)
                .name("Test Product")
                .price(new BigDecimal("99.99"))
                .minStock(5)
                .maxStock(100)
                .build();

        ProductResponse response = mapper.toResponse(product);

        assertNotNull(response);
        assertEquals(product.getId(), response.id());
        assertEquals(product.getName(), response.name());
        assertEquals(product.getPrice(), response.price());
        assertEquals(product.getMinStock(), response.minStock());
        assertEquals(product.getMaxStock(), response.maxStock());
    }

    @Test
    @DisplayName("Should map list of products to list of responses")
    void toResponseList_Successful() {
        Product p1 = Product.builder().id(1L).name("P1").build();
        Product p2 = Product.builder().id(2L).name("P2").build();
        List<Product> products = Arrays.asList(p1, p2);

        List<ProductResponse> responses = mapper.toResponseList(products);

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).id());
        assertEquals(2L, responses.get(1).id());
    }

    @Test
    @DisplayName("Should map Product with category and brand names to ProductResponse")
    void toResponse_WithCategoryAndBrand_Successful() {
        Product product = Product.builder()
                .id(1L)
                .name("Enriched Product")
                .price(new BigDecimal("149.99"))
                .categoryId(10L)
                .categoryName("Electronics")
                .brandId(20L)
                .brandName("Dell")
                .stock(5)
                .minStock(2)
                .maxStock(100)
                .build();

        ProductResponse response = mapper.toResponse(product);

        assertNotNull(response);
        assertEquals(product.getId(), response.id());
        assertEquals(product.getName(), response.name());
        assertEquals(product.getPrice(), response.price());
        assertEquals("Electronics", response.categoryName());
        assertEquals("Dell", response.brandName());
        assertEquals(product.getStock(), response.stock());
    }

    @Test
    @DisplayName("Should map list of Products with names to list of ProductResponse")
    void toResponseList_WithNames_Successful() {
        Product p1 = Product.builder().id(1L).name("E1").categoryName("Cat A").brandName("Brand X").build();
        Product p2 = Product.builder().id(2L).name("E2").categoryName("Cat B").brandName("Brand Y").build();
        List<Product> productList = Arrays.asList(p1, p2);

        List<ProductResponse> responses = mapper.toResponseList(productList);

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("Cat A", responses.get(0).categoryName());
        assertEquals("Brand Y", responses.get(1).brandName());
    }
}

  