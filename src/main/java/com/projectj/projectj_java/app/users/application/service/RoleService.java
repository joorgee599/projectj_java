package com.projectj.projectj_java.app.users.application.service;

import com.projectj.projectj_java.app.users.application.usecase.RoleUseCase;
import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.domain.port.out.PermissionRepositoryPort;
import com.projectj.projectj_java.app.users.domain.port.out.RoleRepositoryPort;
import com.projectj.projectj_java.app.users.domain.exception.UserException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        } else {
            // Load full permissions from repository to ensure consistency
            Set<Permission> fullPermissions = new HashSet<>();
            for (Permission p : role.getPermissions()) {
                if (p.getId() != null) {
                    permissionRepositoryPort.findById(p.getId()).ifPresent(fullPermissions::add);
                }
            }
            role.setPermissions(fullPermissions);
        }
        return roleRepositoryPort.save(role);
    }

    @Override
    @Transactional
    public Role update(Long id, Role role) {
        Role existing = getById(id);
        existing.setName(role.getName());
        existing.setDescription(role.getDescription());
        
        if (role.getPermissions() != null) {
            // Load full permissions from repository to ensure consistency
            Set<Permission> fullPermissions = new HashSet<>();
            for (Permission p : role.getPermissions()) {
                if (p.getId() != null) {
                    permissionRepositoryPort.findById(p.getId()).ifPresent(fullPermissions::add);
                }
            }
            existing.setPermissions(fullPermissions);
        }
        
        return roleRepositoryPort.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getById(id);
        if (roleRepositoryPort.hasUsers(id)) {
            throw new UserException(HttpStatus.CONFLICT, "Cannot delete role: it has assigned users");
        }
        roleRepositoryPort.deleteById(id);
    }

    @Override
    public Role getById(Long id) {
        return roleRepositoryPort.findById(id)
                .orElseThrow(() -> new UserException(HttpStatus.NOT_FOUND, "Role not found"));
    }

    @Override
    public Page<Role> getAll(Pageable pageable) {
        return roleRepositoryPort.findAll(pageable);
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
