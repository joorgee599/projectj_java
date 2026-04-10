package com.projectj.projectj_java.app.users.domain.port.out;

import com.projectj.projectj_java.app.users.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface UserRepositoryPort {
    Page<User> findAll(Pageable pageable);
    List<User> findAll();
    List<User> findAllActive();

    Optional<User> findByEmail(String email);

    User save(User user);

    Optional<User> findById(Long id);

    void softDeleteById(Long id);

    Long createNewUserWithRole(String name, String email, String hashedPassword, String roleName);
    
    boolean existsByEmail(String email);
    
    boolean existsByEmailAndIdNot(String email, Long id);
}
