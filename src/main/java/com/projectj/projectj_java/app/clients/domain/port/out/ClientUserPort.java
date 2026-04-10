package com.projectj.projectj_java.app.clients.domain.port.out;

public interface ClientUserPort {
    boolean existsByEmail(String email);

    Long createClientUser(String name, String email, String temporaryPassword);

    void updateClientUser(Long userId, String name, String email);

    void updateClientUserStatus(Long userId, Integer status);

    void softDeleteClientUser(Long userId);
}