package com.projectj.projectj_java.app.providers.infrastructure.repository;

import com.projectj.projectj_java.app.providers.infrastructure.entity.ProviderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaProviderRepository extends JpaRepository<ProviderEntity, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
}
