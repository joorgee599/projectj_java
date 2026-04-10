package com.projectj.projectj_java.app.users.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long> {
    Optional<RoleEntity> findByName(String name);

    @Query("SELECT COUNT(u) > 0 FROM UserEntity u JOIN u.roles r WHERE r.id = :id AND u.deletedAt IS NULL")
    boolean existsUsersByRoleId(@Param("id") Long id);
}
