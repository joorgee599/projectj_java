package com.projectj.projectj_java.app.inventory.infrastructure.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductDto {
    private Long id;
    private String name;
    private Integer stock;
    private Integer minStock;
    private Integer maxStock;
}
