package com.projectj.projectj_java.app.brands.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.projectj.projectj_java.app.brands.domain.port.out.BrandRepositoryPort;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.mapper.BrandPersistenceMapper;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.repository.SpringDataBrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BrandRepositoryAdapter implements BrandRepositoryPort {

    private final SpringDataBrandRepository repository;
    private final BrandPersistenceMapper mapper;

    @Override
    public List<Brand> findAll() {
        return repository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Brand> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Brand> findAllById(List<Long> ids) {
        return repository.findAllById(ids).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Brand save(Brand brand) {
        return mapper.toDomain(repository.save(mapper.toEntity(brand)));
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
