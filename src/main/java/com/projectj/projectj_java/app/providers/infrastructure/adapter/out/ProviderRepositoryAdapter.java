package com.projectj.projectj_java.app.providers.infrastructure.adapter.out;

import com.projectj.projectj_java.app.providers.domain.model.Provider;
import com.projectj.projectj_java.app.providers.domain.port.out.ProviderRepositoryPort;
import com.projectj.projectj_java.app.providers.infrastructure.entity.ProviderEntity;
import com.projectj.projectj_java.app.providers.infrastructure.mapper.ProviderPersistenceMapper;
import com.projectj.projectj_java.app.providers.infrastructure.repository.JpaProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProviderRepositoryAdapter implements ProviderRepositoryPort {

    private final JpaProviderRepository repository;
    private final ProviderPersistenceMapper mapper;

    @Override
    public Page<Provider> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public List<Provider> findAllActive() {
        return mapper.toDomainList(repository.findAllActive());
    }

    @Override
    public Optional<Provider> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Provider> findAllById(List<Long> ids) {
        return mapper.toDomainList(repository.findAllById(ids));
    }

    @Override
    public Provider save(Provider provider) {
        ProviderEntity entity = mapper.toEntity(provider);
        ProviderEntity savedEntity = repository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public void deleteById(Long id) {
        repository.softDeleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, Long id) {
        return repository.existsByEmailAndIdNot(email, id);
    }
}
