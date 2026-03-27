package com.projectj.projectj_java.app.products.api.dto.request;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProductRequest {
    
    private String name;
    private String description;
    private String code;
    
    @Positive(message = "Price must be positive")
    private BigDecimal price;
    
    private String image;
    private Long categoryId;
    private Long brandId;
    private Integer status;
    private Integer stock;
    private Integer minStock;
    private Integer maxStock;
}
