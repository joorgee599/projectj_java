package com.projectj.projectj_java.app.products.infrastructure.external.adapter;

import com.projectj.projectj_java.app.brands.domain.port.out.BrandRepositoryPort;
import com.projectj.projectj_java.app.products.domain.port.out.BrandPort;
import com.projectj.projectj_java.app.products.infrastructure.external.dto.BrandDto;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Profile("monolith")
@Component
@RequiredArgsConstructor
public class BrandAdapter implements BrandPort {

    private final BrandRepositoryPort brandRepositoryPort;

    @Override
    public Map<Long, String> getNamesById(Set<Long> ids) {
        return brandRepositoryPort.findAllById(new ArrayList<>(ids)).stream()
                .map(brand -> new BrandDto(brand.getId(), brand.getName()))
                .collect(Collectors.toMap(
                        BrandDto::getId,
                        BrandDto::getName
                ));
    }
}