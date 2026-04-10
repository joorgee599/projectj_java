package com.projectj.projectj_java.app.categories.domain.port.out;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CategoryRepositoryPort {
    Page<Category> findAll(Pageable pageable);
    List<Category> findAllActive();
    Optional<Category> findById(Long id);
    List<Category> findAllById(List<Long> ids);
    Category save(Category category);
    void deleteById(Long id);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
}
