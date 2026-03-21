package com.projectj.projectj_java.app.users.application.usecase;

import com.projectj.projectj_java.app.users.domain.model.Role;
import java.util.List;

public interface RoleUseCase {
    Role create(Role role);
    Role update(Long id, Role role);
    void delete(Long id);
    Role getById(Long id);
    List<Role> getAll();
    Role addPermission(Long roleId, Long permissionId);
    Role removePermission(Long roleId, Long permissionId);
}
