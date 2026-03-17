package com.projectj.projectj_java.app.users.application.usecase;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import java.util.List;

public interface PermissionUseCase {
    Permission create(Permission permission);
    Permission update(Long id, Permission permission);
    void delete(Long id);
    Permission getById(Long id);
    List<Permission> getAll();
}
