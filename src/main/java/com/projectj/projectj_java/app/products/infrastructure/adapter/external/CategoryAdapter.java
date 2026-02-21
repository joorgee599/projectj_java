package com.projectj.projectj_java.app.products.infrastructure.adapter.external;

import com.projectj.projectj_java.app.categories.application.usecase.ListCategoriesUseCase;
import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.products.domain.port.out.CategoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Primary
@RequiredArgsConstructor
public class CategoryAdapter implements CategoryPort {

    private final ListCategoriesUseCase listCategoriesUseCase;

    @Override
    public Map<Long, String> obtenerNombresPorIds(Set<Long> ids) {
        return listCategoriesUseCase.executeByIds(ids.stream().toList()).stream()
                .collect(Collectors.toMap(
                        Category::getId,
                        Category::getName));
    }
}
