package com.projectj.projectj_java.app.products.infrastructure.external.adapter;

import com.projectj.projectj_java.app.products.domain.port.out.CategoryPort;
import com.projectj.projectj_java.app.products.infrastructure.external.dto.CategoryDto;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Profile("microservice")
@Component
@RequiredArgsConstructor
public class CategoryAdapterClient implements CategoryPort {

    private final RestClient restClient;

    @Value("${services.categories.url}")
    private String categoriesServiceUrl;

    @Override
    public Map<Long, String> getNamesById(Set<Long> ids) {
        List<CategoryDto> categories = restClient.post()
                .uri(categoriesServiceUrl + "/api/v1/categories/ids")
                .contentType(MediaType.APPLICATION_JSON)
                .body(ids)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        if (categories == null) return Map.of();
        return categories.stream()
                .collect(Collectors.toMap(CategoryDto::getId, CategoryDto::getName));
    }
}
