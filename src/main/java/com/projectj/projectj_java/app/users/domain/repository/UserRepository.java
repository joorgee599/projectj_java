package com.projectj.projectj_java.app.users.domain.repository;

import com.projectj.projectj_java.app.users.domain.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("userRepository")
public interface UserRepository extends JpaRepository<UserModel, String> {

}
