package com.projectj.projectj_java.app.products.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    private Long id;
    private String name;
    private String description;
    private String code;
    private BigDecimal price;
    private String image;
    private Long categoryId;
    private String categoryName;
    private Long brandId;
    private String brandName;
    private Integer status;
    private Integer stock;
    private Integer minStock;
    private Integer maxStock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
