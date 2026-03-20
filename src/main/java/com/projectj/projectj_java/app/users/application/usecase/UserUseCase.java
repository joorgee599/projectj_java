package com.projectj.projectj_java.app.users.application.usecase;

import java.util.List;
import com.projectj.projectj_java.app.users.domain.model.User;

public interface UserUseCase {
    List<User> getUsers();

    User saveUser(User user);
    
    User create(User user, Long roleId);
    
    User update(Long id, User user, Long roleId);
    
    void delete(Long id);
    
    User getById(Long id);
    
    User updateStatus(Long id, Integer status);
    
    User assignRole(Long userId, Long roleId);
    
    User removeRole(Long userId, Long roleId);
}
