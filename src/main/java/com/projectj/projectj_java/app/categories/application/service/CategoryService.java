package com.projectj.projectj_java.app.categories.application.service;

import com.projectj.projectj_java.app.categories.application.usecase.ListCategoriesUseCase;
import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.domain.port.out.CategoryRepositoryPort;
import com.projectj.projectj_java.app.categories.domain.exception.CategoryException;
import com.projectj.projectj_java.app.categories.domain.exception.CategoryExceptionMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService implements ListCategoriesUseCase {

    private final CategoryRepositoryPort repositoryPort;

    @Override
    public List<Category> execute() {
        try {
            return repositoryPort.findAll();
        } catch (Exception e) {
            throw new CategoryException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    CategoryExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    public Optional<Category> executeById(Long id) {
        try {
            return repositoryPort.findById(id);
        } catch (Exception e) {
            throw new CategoryException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    CategoryExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    public List<Category> executeByIds(List<Long> ids) {
        try {
            return repositoryPort.findAllById(ids);
        } catch (Exception e) {
            throw new CategoryException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    CategoryExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }
}
