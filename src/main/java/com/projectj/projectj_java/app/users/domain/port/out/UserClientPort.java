package com.projectj.projectj_java.app.users.domain.port.out;

public interface UserClientPort {
    void softDeleteClientByUserId(Long userId);
}
