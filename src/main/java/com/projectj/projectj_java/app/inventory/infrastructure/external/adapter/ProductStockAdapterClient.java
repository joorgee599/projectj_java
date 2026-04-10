package com.projectj.projectj_java.app.inventory.infrastructure.external.adapter;

import com.projectj.projectj_java.app.inventory.domain.model.ProductStockInfo;
import com.projectj.projectj_java.app.inventory.domain.port.out.ProductStockPort;
import com.projectj.projectj_java.app.inventory.infrastructure.external.dto.ProductDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

/**
 * REST client implementation of ProductStockPort for microservice architecture.
 * Calls the products microservice via HTTP.
 */
@Profile("microservice")
@Component
@RequiredArgsConstructor
public class ProductStockAdapterClient implements ProductStockPort {

    private final RestClient restClient;

    @Value("${services.products.url}")
    private String productsServiceUrl;

    @Override
    public Optional<ProductStockInfo> findById(Long productId) {
        try {
            ProductDto dto = restClient.get()
                    .uri(productsServiceUrl + "/api/v1/products/" + productId)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            
            if (dto == null) return Optional.empty();
            
            return Optional.of(new ProductStockInfo(dto.getId(), dto.getName(), dto.getStock(), dto.getMinStock(), dto.getMaxStock()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void updateStock(Long productId, int newStock) {
        try {
            restClient.patch()
                    .uri(productsServiceUrl + "/api/v1/products/" + productId + "/stock?stock=" + newStock)
                    .contentType(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            // log error but don't throw - stock sync is best-effort
        }
    }
}
