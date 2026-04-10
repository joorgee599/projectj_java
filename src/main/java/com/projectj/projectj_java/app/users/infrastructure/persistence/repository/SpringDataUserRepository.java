package com.projectj.projectj_java.app.users.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataUserRepository extends JpaRepository<UserEntity, Long> {
    @Query("SELECT u FROM UserEntity u WHERE u.email = :email AND u.deletedAt IS NULL")
    Optional<UserEntity> findByEmailAndDeletedAtIsNull(@Param("email") String email);

    @Query("SELECT u FROM UserEntity u WHERE u.deletedAt IS NULL ORDER BY u.createdAt DESC")
    List<UserEntity> findAllNotDeleted();
    
    @Query("SELECT COUNT(u) > 0 FROM UserEntity u WHERE u.email = :email AND u.deletedAt IS NULL")
    boolean existsByEmailAndDeletedAtIsNull(@Param("email") String email);
    
    @Query("SELECT COUNT(u) > 0 FROM UserEntity u WHERE u.email = :email AND u.id <> :id AND u.deletedAt IS NULL")
    boolean existsByEmailAndIdNotAndDeletedAtIsNull(@Param("email") String email, @Param("id") Long id);

    @Modifying
    @Query("UPDATE UserEntity u SET u.status = 0, u.deletedAt = CURRENT_TIMESTAMP WHERE u.id = :id AND u.deletedAt IS NULL")
    void softDeleteById(@Param("id") Long id);

    List<UserEntity> findByStatus(Integer status);
}
