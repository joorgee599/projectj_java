package com.projectj.projectj_java.app.users.application.service;

import com.projectj.projectj_java.app.users.application.usecase.PermissionUseCase;
import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.domain.port.out.PermissionRepositoryPort;
import com.projectj.projectj_java.app.users.domain.exception.UserException;
import com.projectj.projectj_java.app.users.domain.exception.UserExceptionMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService implements PermissionUseCase {

    private final PermissionRepositoryPort repositoryPort;

    @Override
    @Transactional
    public Permission create(Permission permission) {
        if (repositoryPort.findByName(permission.getName()).isPresent()) {
            throw new UserException(HttpStatus.BAD_REQUEST, "Permission already exists");
        }
        return repositoryPort.save(permission);
    }

    @Override
    @Transactional
    public Permission update(Long id, Permission permission) {
        Permission existing = getById(id);
        existing.setName(permission.getName());
        existing.setDescription(permission.getDescription());
        return repositoryPort.save(existing);
    }

    @Override
    public Permission getById(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new UserException(HttpStatus.NOT_FOUND, "Permission not found"));
    }

    @Override
    public Page<Permission> getAll(Pageable pageable) {
        return repositoryPort.findAll(pageable);
    }

    @Override
    public List<Permission> getAllUnpaged() {
        return repositoryPort.findAll();
    }
}
