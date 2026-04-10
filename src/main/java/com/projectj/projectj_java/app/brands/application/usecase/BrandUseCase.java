package com.projectj.projectj_java.app.brands.application.usecase;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BrandUseCase {
    Brand create(Brand brand);
    Brand update(Long id, Brand brand);
    void delete(Long id);
    Brand getById(Long id);
    Page<Brand> getAll(Pageable pageable);
    List<Brand> getAllActive();
    List<Brand> getAllByIds(List<Long> ids);
    Brand updateStatus(Long id, Integer status);
}
