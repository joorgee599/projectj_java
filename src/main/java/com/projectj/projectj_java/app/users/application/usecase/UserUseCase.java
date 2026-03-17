package com.projectj.projectj_java.app.users.application.usecase;

import java.util.List;
import com.projectj.projectj_java.app.users.domain.model.User;

public interface UserUseCase {
    List<User> getUsers();

    User saveUser(User user);
}
