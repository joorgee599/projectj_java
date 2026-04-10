package com.projectj.projectj_java.app.users.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.domain.port.out.RoleRepositoryPort;
import com.projectj.projectj_java.app.users.domain.port.out.UserRepositoryPort;
import com.projectj.projectj_java.app.users.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.projectj.projectj_java.app.users.infrastructure.persistence.repository.SpringDataUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final SpringDataUserRepository repository;
    private final UserPersistenceMapper mapper;
    private final RoleRepositoryPort roleRepositoryPort;

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmailAndDeletedAtIsNull(email).map(mapper::toDomain);
    }

    @Override
    public User save(User user) {
        return mapper.toDomain(repository.save(mapper.toEntity(user)));
    }

    @Override
    public Optional<User> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public List<User> findAll() {
        return mapper.toDomainList(repository.findAllNotDeleted());
    }

    @Override
    public List<User> findAllActive() {
        return mapper.toDomainList(repository.findByStatus(1));
    }

    @Override
    public void softDeleteById(Long id) {
        repository.softDeleteById(id);
    }

    @Override
    public Long createNewUserWithRole(String name, String email, String hashedPassword, String roleName) {
        Role role = roleRepositoryPort.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Role not found: " + roleName));

        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = User.builder()
                .name(name)
                .email(email)
                .password(hashedPassword)
                .status(1)
                .roles(roles)
                .directPermissions(new HashSet<>())
                .build();

        return repository.save(mapper.toEntity(user)).getId();
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmailAndDeletedAtIsNull(email);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, Long id) {
        return repository.existsByEmailAndIdNotAndDeletedAtIsNull(email, id);
    }
}
