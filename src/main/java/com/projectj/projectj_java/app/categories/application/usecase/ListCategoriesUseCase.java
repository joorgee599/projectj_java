package com.projectj.projectj_java.app.categories.application.usecase;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import java.util.List;
import java.util.Optional;

public interface ListCategoriesUseCase {
    List<Category> execute();

    Optional<Category> executeById(Long id);

    List<Category> executeByIds(List<Long> ids);
}
