package com.projectj.projectj_java.app.users.application.service;

import com.projectj.projectj_java.app.users.application.usecase.RoleUseCase;
import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.domain.port.out.PermissionRepositoryPort;
import com.projectj.projectj_java.app.users.domain.port.out.RoleRepositoryPort;
import com.projectj.projectj_java.app.users.domain.exception.UserException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService implements RoleUseCase {

    private final RoleRepositoryPort roleRepositoryPort;
    private final PermissionRepositoryPort permissionRepositoryPort;

    @Override
    @Transactional
    public Role create(Role role) {
        if (roleRepositoryPort.findByName(role.getName()).isPresent()) {
            throw new UserException(HttpStatus.BAD_REQUEST, "Role already exists");
        }
        if (role.getPermissions() == null) {
            role.setPermissions(new HashSet<>());
        }
        return roleRepositoryPort.save(role);
    }

    @Override
    @Transactional
    public Role update(Long id, Role role) {
        Role existing = getById(id);
        existing.setName(role.getName());
        existing.setDescription(role.getDescription());
        return roleRepositoryPort.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getById(id);
        roleRepositoryPort.deleteById(id);
    }

    @Override
    public Role getById(Long id) {
        return roleRepositoryPort.findById(id)
                .orElseThrow(() -> new UserException(HttpStatus.NOT_FOUND, "Role not found"));
    }

    @Override
    public List<Role> getAll() {
        return roleRepositoryPort.findAll();
    }

    @Override
    @Transactional
    public Role addPermission(Long roleId, Long permissionId) {
        Role role = getById(roleId);
        Permission permission = permissionRepositoryPort.findById(permissionId)
                .orElseThrow(() -> new UserException(HttpStatus.NOT_FOUND, "Permission not found"));
        
        if (role.getPermissions() == null) {
            role.setPermissions(new HashSet<>());
        }
        role.getPermissions().add(permission);
        return roleRepositoryPort.save(role);
    }

    @Override
    @Transactional
    public Role removePermission(Long roleId, Long permissionId) {
        Role role = getById(roleId);
        if (role.getPermissions() != null) {
            role.getPermissions().removeIf(p -> p.getId().equals(permissionId));
        }
        return roleRepositoryPort.save(role);
    }
}
