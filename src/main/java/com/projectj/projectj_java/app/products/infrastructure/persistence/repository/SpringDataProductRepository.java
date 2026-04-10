package com.projectj.projectj_java.app.products.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.products.infrastructure.persistence.entity.ProductJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataProductRepository extends JpaRepository<ProductJpaEntity, Long> {
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);

    @Modifying
    @Query("UPDATE ProductJpaEntity p SET p.deletedAt = CURRENT_TIMESTAMP WHERE p.id = :id")
    void softDeleteById(@Param("id") Long id);

    @Query("SELECT p FROM ProductJpaEntity p WHERE p.status = 1 ORDER BY p.name ASC")
    List<ProductJpaEntity> findAllActive();
}
