package com.projectj.projectj_java.app.categories.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.domain.port.out.CategoryRepositoryPort;
import com.projectj.projectj_java.app.categories.infrastructure.persistence.mapper.CategoryPersistenceMapper;
import com.projectj.projectj_java.app.categories.infrastructure.persistence.repository.SpringDataCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CategoryRepositoryAdapter implements CategoryRepositoryPort {

    private final SpringDataCategoryRepository repository;
    private final CategoryPersistenceMapper mapper;

    @Override
    public Page<Category> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public List<Category> findAllActive() {
        return repository.findAllActive().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Category> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Category> findAllById(List<Long> ids) {
        return repository.findAllById(ids).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Category save(Category category) {
        return mapper.toDomain(repository.save(mapper.toEntity(category)));
    }

    @Override
    public void deleteById(Long id) {
        repository.softDeleteById(id);
    }

    @Override
    public boolean existsByName(String name) {
        return repository.existsByName(name);
    }

    @Override
    public boolean existsByNameAndIdNot(String name, Long id) {
        return repository.existsByNameAndIdNot(name, id);
    }
}
