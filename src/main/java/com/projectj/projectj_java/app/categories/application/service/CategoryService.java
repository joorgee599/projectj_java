package com.projectj.projectj_java.app.categories.application.service;

import com.projectj.projectj_java.app.categories.application.usecase.CategoryUseCase;
import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.domain.port.out.CategoryRepositoryPort;
import com.projectj.projectj_java.app.categories.domain.exception.CategoryException;
import com.projectj.projectj_java.app.categories.domain.exception.CategoryExceptionMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService implements CategoryUseCase {

    private final CategoryRepositoryPort repositoryPort;

    @Override
    @Transactional
    public Category create(Category category) {
        if (repositoryPort.existsByName(category.getName())) {
            throw new CategoryException(
                    HttpStatus.BAD_REQUEST,
                    CategoryExceptionMessages.CATEGORY_ALREADY_EXISTS.getMessage());
        }
        category.setStatus(1);
        return repositoryPort.save(category);
    }

    @Override
    @Transactional
    public Category update(Long id, Category category) {
        Category existingCategory = repositoryPort.findById(id)
                .orElseThrow(() -> new CategoryException(
                        HttpStatus.NOT_FOUND,
                        CategoryExceptionMessages.CATEGORY_NOT_FOUND.getMessage()));

        if (category.getName() != null && !category.getName().equals(existingCategory.getName())) {
            if (repositoryPort.existsByNameAndIdNot(category.getName(), id)) {
                throw new CategoryException(
                        HttpStatus.BAD_REQUEST,
                        CategoryExceptionMessages.CATEGORY_ALREADY_EXISTS.getMessage());
            }
        }

        if (category.getName() != null) existingCategory.setName(category.getName());
        if (category.getDescription() != null) existingCategory.setDescription(category.getDescription());
        if (category.getStatus() != null) existingCategory.setStatus(category.getStatus());

        existingCategory.setId(id);
        return repositoryPort.save(existingCategory);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repositoryPort.findById(id)
                .orElseThrow(() -> new CategoryException(
                        HttpStatus.NOT_FOUND,
                        CategoryExceptionMessages.CATEGORY_NOT_FOUND.getMessage()));
        repositoryPort.deleteById(id);
    }

    @Override
    public Category getById(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new CategoryException(
                        HttpStatus.NOT_FOUND,
                        CategoryExceptionMessages.CATEGORY_NOT_FOUND.getMessage()));
    }

    @Override
    public Page<Category> getAll(Pageable pageable) {
        return repositoryPort.findAll(pageable);
    }

    @Override
    public List<Category> getAllActive() {
        return repositoryPort.findAllActive();
    }

    @Override
    public List<Category> getAllByIds(List<Long> ids) {
        return repositoryPort.findAllById(ids);
    }

    @Override
    @Transactional
    public Category updateStatus(Long id, Integer status) {
        Category existingCategory = repositoryPort.findById(id)
                .orElseThrow(() -> new CategoryException(
                        HttpStatus.NOT_FOUND,
                        CategoryExceptionMessages.CATEGORY_NOT_FOUND.getMessage()));

        existingCategory.setStatus(status);
        return repositoryPort.save(existingCategory);
    }
}
   
