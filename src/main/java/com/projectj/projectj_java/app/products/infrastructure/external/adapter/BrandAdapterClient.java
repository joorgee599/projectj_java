package com.projectj.projectj_java.app.products.infrastructure.external.adapter;

import com.projectj.projectj_java.app.products.domain.port.out.BrandPort;
import com.projectj.projectj_java.app.products.infrastructure.external.dto.BrandDto;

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
public class BrandAdapterClient implements BrandPort {

    private final RestClient restClient;

    @Value("${services.brands.url}")
    private String brandsServiceUrl;

    @Override
    public Map<Long, String> getNamesById(Set<Long> ids) {
        List<BrandDto> brands = restClient.post()
                .uri(brandsServiceUrl + "/api/v1/brands/ids")
                .contentType(MediaType.APPLICATION_JSON)
                .body(ids)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        if (brands == null) return Map.of();
        return brands.stream()
                .collect(Collectors.toMap(BrandDto::getId, BrandDto::getName));
    }
}