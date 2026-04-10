package com.projectj.projectj_java.app.categories.application.usecase;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CategoryUseCase {
    Category create(Category category);
    Category update(Long id, Category category);
    void delete(Long id);
    Category getById(Long id);
    Page<Category> getAll(Pageable pageable);
    List<Category> getAllActive();
    List<Category> getAllByIds(List<Long> ids);
    Category updateStatus(Long id, Integer status);
}
