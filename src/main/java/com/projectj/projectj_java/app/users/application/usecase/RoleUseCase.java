package com.projectj.projectj_java.app.users.application.usecase;

import com.projectj.projectj_java.app.users.domain.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface RoleUseCase {
    Role create(Role role);
    Role update(Long id, Role role);
    void delete(Long id);
    Role getById(Long id);
    Page<Role> getAll(Pageable pageable);
    List<Role> getAll();
    Role addPermission(Long roleId, Long permissionId);
    Role removePermission(Long roleId, Long permissionId);
}
