package com.projectj.projectj_java.app.users.domain.port.out;

import com.projectj.projectj_java.app.users.domain.model.User;
import java.util.List;
import java.util.Optional;

public interface UserRepositoryPort {
    List<User> findAll();

    Optional<User> findByEmail(String email);

    User save(User user);

    Optional<User> findById(Long id);

    void deleteById(Long id);
    
    boolean existsByEmail(String email);
    
    boolean existsByEmailAndIdNot(String email, Long id);
}
