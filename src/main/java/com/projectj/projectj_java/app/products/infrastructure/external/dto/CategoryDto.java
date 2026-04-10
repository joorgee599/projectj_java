package com.projectj.projectj_java.app.products.infrastructure.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lightweight DTO used to deserialize category data from the categories microservice.
 * Kept in the domain/model/external layer so the infrastructure adapter can reference it.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryDto {
    private Long id;
    private String name;
}
