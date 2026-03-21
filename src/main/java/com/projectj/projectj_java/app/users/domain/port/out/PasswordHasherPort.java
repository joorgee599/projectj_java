package com.projectj.projectj_java.app.users.domain.port.out;

public interface PasswordHasherPort {
    String hash(String password);

    boolean matches(String rawPassword, String hashedWith);
}
