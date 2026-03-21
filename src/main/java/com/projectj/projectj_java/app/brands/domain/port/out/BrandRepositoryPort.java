package com.projectj.projectj_java.app.brands.domain.port.out;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import java.util.List;
import java.util.Optional;

public interface BrandRepositoryPort {
    List<Brand> findAll();
    Optional<Brand> findById(Long id);
    List<Brand> findAllById(List<Long> ids);
    Brand save(Brand brand);
    void deleteById(Long id);
}
