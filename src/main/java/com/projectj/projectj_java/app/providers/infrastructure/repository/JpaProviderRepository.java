package com.projectj.projectj_java.app.providers.infrastructure.repository;

import com.projectj.projectj_java.app.providers.infrastructure.entity.ProviderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaProviderRepository extends JpaRepository<ProviderEntity, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);

    @Modifying
    @Query("UPDATE ProviderEntity p SET p.deletedAt = CURRENT_TIMESTAMP WHERE p.id = :id")
    void softDeleteById(@Param("id") Long id);

    @Query("SELECT p FROM ProviderEntity p WHERE p.status = 1 ORDER BY p.name ASC")
    List<ProviderEntity> findAllActive();
}
