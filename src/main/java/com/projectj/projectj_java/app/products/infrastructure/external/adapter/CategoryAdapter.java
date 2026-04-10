package com.projectj.projectj_java.app.products.infrastructure.external.adapter;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.domain.port.out.CategoryRepositoryPort;
import com.projectj.projectj_java.app.products.domain.port.out.CategoryPort;
import com.projectj.projectj_java.app.products.infrastructure.external.dto.CategoryDto;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Profile("monolith")
@Component
@RequiredArgsConstructor
public class CategoryAdapter implements CategoryPort {

    private final CategoryRepositoryPort categoryRepositoryPort;

    @Override
    public Map<Long, String> getNamesById(Set<Long> ids) {
        return categoryRepositoryPort.findAllById(ids.stream().toList()).stream()
                .map(category -> new CategoryDto(category.getId(), category.getName()))
                .collect(Collectors.toMap(
                        CategoryDto::getId,
                        CategoryDto::getName));
    }
}
