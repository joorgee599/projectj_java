package com.projectj.projectj_java.app.products.infrastructure.adapter.external;

import com.projectj.projectj_java.app.brands.application.usecase.ListBrandsUseCase;
import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.projectj.projectj_java.app.products.domain.port.out.BrandPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Primary
@RequiredArgsConstructor
public class BrandAdapter implements BrandPort {

    private final ListBrandsUseCase listBrandsUseCase;

    @Override
    public Map<Long, String> obtenerNombresPorIds(Set<Long> ids) {
        return listBrandsUseCase.executeByIds(ids.stream().toList()).stream()
                .collect(Collectors.toMap(
                        Brand::getId,
                        Brand::getName));
    }
}
