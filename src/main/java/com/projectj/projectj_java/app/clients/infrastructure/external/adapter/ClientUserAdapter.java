package com.projectj.projectj_java.app.clients.infrastructure.external.adapter;

import com.projectj.projectj_java.app.clients.domain.port.out.ClientUserPort;
import com.projectj.projectj_java.app.users.domain.port.out.PasswordHasherPort;
import com.projectj.projectj_java.app.users.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("monolith")
@Component
@RequiredArgsConstructor
public class ClientUserAdapter implements ClientUserPort {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordHasherPort passwordHasherPort;

    @Override
    public boolean existsByEmail(String email) {
        return userRepositoryPort.existsByEmail(email);
    }

    @Override
    public Long createClientUser(String name, String email, String temporaryPassword) {
        return userRepositoryPort.createNewUserWithRole(
                name, email, passwordHasherPort.hash(temporaryPassword), "CLIENT");
    }

    @Override
    public void updateClientUser(Long userId, String name, String email) {
        var user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Linked user not found"));
        if (name != null) user.setName(name);
        if (email != null) user.setEmail(email);
        userRepositoryPort.save(user);
    }

    @Override
    public void updateClientUserStatus(Long userId, Integer status) {
        var user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Linked user not found"));
        user.setStatus(status);
        userRepositoryPort.save(user);
    }

    @Override
    public void softDeleteClientUser(Long userId) {
        userRepositoryPort.softDeleteById(userId);
    }
}