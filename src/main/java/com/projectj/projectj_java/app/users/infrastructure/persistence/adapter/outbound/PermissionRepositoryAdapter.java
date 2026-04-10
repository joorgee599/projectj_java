package com.projectj.projectj_java.app.users.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.domain.port.out.PermissionRepositoryPort;
import com.projectj.projectj_java.app.users.infrastructure.persistence.mapper.PermissionPersistenceMapper;
import com.projectj.projectj_java.app.users.infrastructure.persistence.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PermissionRepositoryAdapter implements PermissionRepositoryPort {

    private final PermissionRepository repository;
    private final PermissionPersistenceMapper mapper;

    @Override
    public Permission save(Permission permission) {
        return mapper.toDomain(repository.save(mapper.toEntity(permission)));
    }

    @Override
    public Optional<Permission> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<Permission> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public List<Permission> findAll() {
        return repository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

  

    @Override
    public Optional<Permission> findByName(String name) {
        return repository.findByName(name).map(mapper::toDomain);
    }
}
