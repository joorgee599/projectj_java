package com.projectj.projectj_java.app.users.domain.port.out;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import java.util.List;
import java.util.Optional;

public interface PermissionRepositoryPort {
    Permission save(Permission permission);
    Optional<Permission> findById(Long id);
    List<Permission> findAll();
    void deleteById(Long id);
    Optional<Permission> findByName(String name);
}
