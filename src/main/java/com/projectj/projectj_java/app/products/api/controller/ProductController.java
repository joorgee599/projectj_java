package com.projectj.projectj_java.app.products.api.controller;

import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.api.mapper.ProductApiMapper;
import com.projectj.projectj_java.app.products.application.usecase.ListProductsUseCase;
import com.projectj.projectj_java.shared.response.ApiReturn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products API", description = "Operations related to products.")
public class ProductController {

    private final ListProductsUseCase listProductsUseCase;
    private final ProductApiMapper apiMapper;

    @Operation(summary = "List all products", description = "Returns a list of all products in the database with category and brand names.")
    @GetMapping
    public ResponseEntity<ApiReturn<List<ProductResponse>>> listProducts() {
        List<ProductResponse> products = listProductsUseCase.executeEnriched();
        return ResponseEntity.ok(ApiReturn.ok("Products list retrieved successfully", products));
    }
}
