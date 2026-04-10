package com.projectj.projectj_java.app.users.infrastructure.external.adapter;

import com.projectj.projectj_java.app.clients.domain.port.out.ClientRepositoryPort;
import com.projectj.projectj_java.app.users.domain.port.out.UserClientPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("monolith")
@Component
@RequiredArgsConstructor
public class UserClientAdapter implements UserClientPort {

    private final ClientRepositoryPort clientRepositoryPort;

    @Override
    public void softDeleteClientByUserId(Long userId) {
        clientRepositoryPort.softDeleteByUserId(userId);
    }
}
