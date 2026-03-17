package com.projectj.projectj_java.app.categories.application.service;

import com.projectj.projectj_java.app.categories.application.usecase.CategoryUseCase;
import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.domain.port.out.CategoryRepositoryPort;
import com.projectj.projectj_java.app.categories.domain.exception.CategoryException;
import com.projectj.projectj_java.app.categories.domain.exception.CategoryExceptionMessages;
import lombok.RequiredArgsConstructor;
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
        // Set default status if not provided
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        return repositoryPort.save(category);
    }

    @Override
    @Transactional
    public Category update(Long id, Category category) {
        Category existingCategory = repositoryPort.findById(id)
                .orElseThrow(() -> new CategoryException(
                        HttpStatus.NOT_FOUND,
                        CategoryExceptionMessages.CATEGORY_NOT_FOUND.getMessage()));

        if (category.getName() != null) existingCategory.setName(category.getName());
        if (category.getDescription() != null) existingCategory.setDescription(category.getDescription());
        if (category.getStatus() != null) existingCategory.setStatus(category.getStatus());

        existingCategory.setId(id);
        return repositoryPort.save(existingCategory);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repositoryPort.findById(id).isPresent()) {
            throw new CategoryException(
                    HttpStatus.NOT_FOUND,
                    CategoryExceptionMessages.CATEGORY_NOT_FOUND.getMessage());
        }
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
    public List<Category> getAll() {
        try {
            return repositoryPort.findAll();
        } catch (Exception e) {
            throw new CategoryException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    CategoryExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    public List<Category> getAllByIds(List<Long> ids) {
        try {
            return repositoryPort.findAllById(ids);
        } catch (Exception e) {
            throw new CategoryException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    CategoryExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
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
