package com.projectj.projectj_java.app.brands.application.service;

import com.projectj.projectj_java.app.brands.application.usecase.ListBrandsUseCase;
import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.projectj.projectj_java.app.brands.domain.port.out.BrandRepositoryPort;
import com.projectj.projectj_java.app.brands.domain.exception.BrandException;
import com.projectj.projectj_java.app.brands.domain.exception.BrandExceptionMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BrandService implements ListBrandsUseCase {

    private final BrandRepositoryPort repositoryPort;

    @Override
    public List<Brand> execute() {
        try {
            return repositoryPort.findAll();
        } catch (Exception e) {
            throw new BrandException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    BrandExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    public Optional<Brand> executeById(Long id) {
        try {
            return repositoryPort.findById(id);
        } catch (Exception e) {
            throw new BrandException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    BrandExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    public List<Brand> executeByIds(List<Long> ids) {
        try {
            return repositoryPort.findAllById(ids);
        } catch (Exception e) {
            throw new BrandException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    BrandExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }
}
