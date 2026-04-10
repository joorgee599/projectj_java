package com.projectj.projectj_java.app.users.application.usecase;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface PermissionUseCase {
    Permission create(Permission permission);
    Permission update(Long id, Permission permission);
    Permission getById(Long id);
    Page<Permission> getAll(Pageable pageable);
    List<Permission> getAllUnpaged();
}
