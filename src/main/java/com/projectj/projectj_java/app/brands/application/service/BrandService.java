package com.projectj.projectj_java.app.brands.application.service;

import com.projectj.projectj_java.app.brands.application.usecase.BrandUseCase;
import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.projectj.projectj_java.app.brands.domain.port.out.BrandRepositoryPort;
import com.projectj.projectj_java.app.brands.domain.exception.BrandException;
import com.projectj.projectj_java.app.brands.domain.exception.BrandExceptionMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandService implements BrandUseCase {

    private final BrandRepositoryPort repositoryPort;

    @Override
    @Transactional
    public Brand create(Brand brand) {
        // Set default status if not provided
        if (brand.getStatus() == null) {
            brand.setStatus(1);
        }
        return repositoryPort.save(brand);
    }

    @Override
    @Transactional
    public Brand update(Long id, Brand brand) {
        Brand existingBrand = repositoryPort.findById(id)
                .orElseThrow(() -> new BrandException(
                        HttpStatus.NOT_FOUND,
                        BrandExceptionMessages.BRAND_NOT_FOUND.getMessage()));

        if (brand.getName() != null) existingBrand.setName(brand.getName());
        if (brand.getDescription() != null) existingBrand.setDescription(brand.getDescription());
        if (brand.getStatus() != null) existingBrand.setStatus(brand.getStatus());

        existingBrand.setId(id);
        return repositoryPort.save(existingBrand);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repositoryPort.findById(id).isPresent()) {
            throw new BrandException(
                    HttpStatus.NOT_FOUND,
                    BrandExceptionMessages.BRAND_NOT_FOUND.getMessage());
        }
        repositoryPort.deleteById(id);
    }

    @Override
    public Brand getById(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new BrandException(
                        HttpStatus.NOT_FOUND,
                        BrandExceptionMessages.BRAND_NOT_FOUND.getMessage()));
    }

    @Override
    public List<Brand> getAll() {
        try {
            return repositoryPort.findAll();
        } catch (Exception e) {
            throw new BrandException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    BrandExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    public List<Brand> getAllByIds(List<Long> ids) {
        try {
            return repositoryPort.findAllById(ids);
        } catch (Exception e) {
            throw new BrandException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    BrandExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    @Transactional
    public Brand updateStatus(Long id, Integer status) {
        Brand existingBrand = repositoryPort.findById(id)
                .orElseThrow(() -> new BrandException(
                        HttpStatus.NOT_FOUND,
                        BrandExceptionMessages.BRAND_NOT_FOUND.getMessage()));
        
        existingBrand.setStatus(status);
        return repositoryPort.save(existingBrand);
    }
}
