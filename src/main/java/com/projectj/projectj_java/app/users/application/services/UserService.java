package com.projectj.projectj_java.app.users.application.services;

import com.projectj.projectj_java.app.users.domain.model.UserModel;
import java.util.List;

import org.springframework.stereotype.Service;

import com.projectj.projectj_java.app.users.domain.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service("userService")
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<UserModel> getUsers() {
        return userRepository.findAll();
    }

}
