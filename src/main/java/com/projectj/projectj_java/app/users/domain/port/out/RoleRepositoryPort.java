package com.projectj.projectj_java.app.users.domain.port.out;

import com.projectj.projectj_java.app.users.domain.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface RoleRepositoryPort {
    Role save(Role role);
    Optional<Role> findById(Long id);
    Page<Role> findAll(Pageable pageable);
    List<Role> findAll();
    boolean hasUsers(Long id);
    void deleteById(Long id);
    Optional<Role> findByName(String name);
}
