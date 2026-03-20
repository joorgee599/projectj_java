package com.projectj.projectj_java.app.users.application.service;

import com.projectj.projectj_java.app.users.domain.exception.UserException;
import com.projectj.projectj_java.app.users.domain.exception.UserExceptionMessages;
import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.application.usecase.UserUseCase;
import com.projectj.projectj_java.app.users.domain.port.out.UserRepositoryPort;
import com.projectj.projectj_java.app.users.domain.port.out.RoleRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service("userService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService implements UserUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final RoleRepositoryPort roleRepositoryPort;
    private final com.projectj.projectj_java.app.users.domain.port.out.PasswordHasherPort passwordHasherPort;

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

    @Override
    @Transactional
    public User saveUser(User user) {
        if (user.getPassword() != null) {
            user.setPassword(passwordHasherPort.hash(user.getPassword()));
        }
        return userRepositoryPort.save(user);
    }

    @Override
    @Transactional
    public User create(User user, Long roleId) {
        // Validate email doesn't exist
        if (userRepositoryPort.existsByEmail(user.getEmail())) {
            throw new UserException(
                    HttpStatus.BAD_REQUEST,
                    UserExceptionMessages.EMAIL_ALREADY_EXISTS.getMessage());
        }

        // Validate role exists
        Role role = roleRepositoryPort.findById(roleId)
                .orElseThrow(() -> new UserException(
                        HttpStatus.BAD_REQUEST,
                        "Role not found"));

        // Hash password
        user.setPassword(passwordHasherPort.hash(user.getPassword()));

        // Set default status if not provided
        if (user.getStatus() == null) {
            user.setStatus(1); // Active by default
        }

        // Assign role
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        return userRepositoryPort.save(user);
    }

    @Override
    @Transactional
    public User update(Long id, User user, Long roleId) {
        // Validate user exists
        User existingUser = userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserException(
                        HttpStatus.NOT_FOUND,
                        UserExceptionMessages.USER_NOT_FOUND.getMessage()));

        // Validate email is unique (excluding current user)
        if (user.getEmail() != null && 
            !user.getEmail().equals(existingUser.getEmail()) &&
            userRepositoryPort.existsByEmail(user.getEmail())) {
            throw new UserException(
                    HttpStatus.BAD_REQUEST,
                    UserExceptionMessages.EMAIL_ALREADY_EXISTS.getMessage());
        }

        // Update fields if provided
        if (user.getName() != null) {
            existingUser.setName(user.getName());
        }
        if (user.getEmail() != null) {
            existingUser.setEmail(user.getEmail());
        }
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existingUser.setPassword(passwordHasherPort.hash(user.getPassword()));
        }
        if (user.getStatus() != null) {
            existingUser.setStatus(user.getStatus());
        }

        // Update role if provided
        if (roleId != null) {
            Role role = roleRepositoryPort.findById(roleId)
                    .orElseThrow(() -> new UserException(
                            HttpStatus.BAD_REQUEST,
                            "Role not found"));
            Set<Role> roles = new HashSet<>();
            roles.add(role);
            existingUser.setRoles(roles);
        }

        return userRepositoryPort.save(existingUser);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // Validate user exists
        if (!userRepositoryPort.findById(id).isPresent()) {
            throw new UserException(
                    HttpStatus.NOT_FOUND,
                    UserExceptionMessages.USER_NOT_FOUND.getMessage());
        }
        userRepositoryPort.deleteById(id);
    }

    @Override
    public User getById(Long id) {
        return userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserException(
                        HttpStatus.NOT_FOUND,
                        UserExceptionMessages.USER_NOT_FOUND.getMessage()));
    }

    @Override
    @Transactional
    public User updateStatus(Long id, Integer status) {
        User user = userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserException(
                        HttpStatus.NOT_FOUND,
                        UserExceptionMessages.USER_NOT_FOUND.getMessage()));
        
        user.setStatus(status);
        
        return userRepositoryPort.save(user);
    }

    @Override
    @Transactional
    public User assignRole(Long userId, Long roleId) {
        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new UserException(
                        HttpStatus.NOT_FOUND,
                        UserExceptionMessages.USER_NOT_FOUND.getMessage()));

        Role role = roleRepositoryPort.findById(roleId)
                .orElseThrow(() -> new UserException(
                        HttpStatus.BAD_REQUEST,
                        "Role not found"));

        if (user.getRoles() == null) {
            user.setRoles(new HashSet<>());
        }
        user.getRoles().add(role);

        return userRepositoryPort.save(user);
    }

    @Override
    @Transactional
    public User removeRole(Long userId, Long roleId) {
        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new UserException(
                        HttpStatus.NOT_FOUND,
                        UserExceptionMessages.USER_NOT_FOUND.getMessage()));

        Role role = roleRepositoryPort.findById(roleId)
                .orElseThrow(() -> new UserException(
                        HttpStatus.BAD_REQUEST,
                        "Role not found"));

        if (user.getRoles() != null) {
            user.getRoles().removeIf(r -> r.getId().equals(roleId));
        }

        return userRepositoryPort.save(user);
    }
}
