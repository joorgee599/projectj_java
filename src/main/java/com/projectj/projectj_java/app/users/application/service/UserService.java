package com.projectj.projectj_java.app.users.application.service;

import com.projectj.projectj_java.app.users.domain.exception.UserException;
import com.projectj.projectj_java.app.users.domain.exception.UserExceptionMessages;
import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.application.usecase.UserUseCase;
import com.projectj.projectj_java.app.users.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("userService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService implements UserUseCase {

    private final UserRepositoryPort userRepositoryPort;

    @Override
    public List<User> getUsers() {
        try {
            return userRepositoryPort.findAll();
        } catch (Exception e) {
            throw new UserException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    UserExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }
}
