package com.projectj.projectj_java.app.brands.domain.port.out;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BrandRepositoryPort {
    Page<Brand> findAll(Pageable pageable);
    List<Brand> findAllActive();
    Optional<Brand> findById(Long id);
    List<Brand> findAllById(List<Long> ids);
    Brand save(Brand brand);
    void deleteById(Long id);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
}
