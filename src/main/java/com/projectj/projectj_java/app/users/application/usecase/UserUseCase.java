package com.projectj.projectj_java.app.users.application.usecase;

import java.util.List;
import java.util.Set;
import com.projectj.projectj_java.app.users.domain.model.User;

public interface UserUseCase {
    List<User> getUsers();

    User saveUser(User user);
    
    User create(User user, Set<Long> roleIds, Set<Long> permissionIds);
    
    User update(Long id, User user, Set<Long> roleIds, Set<Long> permissionIds);
    
    void delete(Long id);
    
    User getById(Long id);
    
    User updateStatus(Long id, Integer status);
    
    User assignRole(Long userId, Long roleId);
    
    User removeRole(Long userId, Long roleId);
}
