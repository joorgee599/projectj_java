package com.projectj.projectj_java.app.categories.domain.port.out;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryRepositoryPort {
    List<Category> findAll();
    Optional<Category> findById(Long id);
    List<Category> findAllById(List<Long> ids);
    Category save(Category category);
    void deleteById(Long id);
}
