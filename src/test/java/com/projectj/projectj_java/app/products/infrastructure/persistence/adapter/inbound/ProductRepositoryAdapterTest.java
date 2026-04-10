package com.projectj.projectj_java.app.products.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.products.domain.model.Product;
import com.projectj.projectj_java.app.products.infrastructure.persistence.adapter.outbound.ProductRepositoryAdapter;
import com.projectj.projectj_java.app.products.infrastructure.persistence.entity.ProductJpaEntity;
import com.projectj.projectj_java.app.products.infrastructure.persistence.mapper.ProductPersistenceMapper;
import com.projectj.projectj_java.app.products.infrastructure.persistence.repository.SpringDataProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryAdapterTest {

    @Mock
    private SpringDataProductRepository repository;

    @Mock
    private ProductPersistenceMapper mapper;

    @InjectMocks
    private ProductRepositoryAdapter adapter;

    private ProductJpaEntity productEntity;
    private Product productDomain;

    @BeforeEach
    void setUp() {
        productEntity = ProductJpaEntity.builder()
                .id(1L)
                .name("Product 1")
                .price(BigDecimal.TEN)
                .build();

        productDomain = Product.builder()
                .id(1L)
                .name("Product 1")
                .price(BigDecimal.TEN)
                .build();
    }

    @Test
    void findAll_ShouldReturnDomainList() {
        when(repository.findAll()).thenReturn(List.of(productEntity));
        when(mapper.toDomain(productEntity)).thenReturn(productDomain);

        List<Product> result = adapter.findAll();

        assertEquals(1, result.size());
        assertEquals("Product 1", result.get(0).getName());
    }
}
