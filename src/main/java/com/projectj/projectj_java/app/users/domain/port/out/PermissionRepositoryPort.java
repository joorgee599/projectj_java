package com.projectj.projectj_java.app.users.domain.port.out;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface PermissionRepositoryPort {
    Permission save(Permission permission);
    Optional<Permission> findById(Long id);
    Page<Permission> findAll(Pageable pageable);
    List<Permission> findAll();
    Optional<Permission> findByName(String name);
}
