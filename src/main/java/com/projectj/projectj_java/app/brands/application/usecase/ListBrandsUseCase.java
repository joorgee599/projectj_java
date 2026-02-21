package com.projectj.projectj_java.app.brands.application.usecase;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import java.util.List;
import java.util.Optional;

public interface ListBrandsUseCase {
    List<Brand> execute();

    Optional<Brand> executeById(Long id);

    List<Brand> executeByIds(List<Long> ids);
}
