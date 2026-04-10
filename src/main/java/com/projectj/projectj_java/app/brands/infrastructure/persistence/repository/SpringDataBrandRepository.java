package com.projectj.projectj_java.app.brands.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.brands.infrastructure.persistence.entity.BrandJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataBrandRepository extends JpaRepository<BrandJpaEntity, Long> {
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);

    @Modifying
    @Query("UPDATE BrandJpaEntity b SET b.deletedAt = CURRENT_TIMESTAMP WHERE b.id = :id")
    void softDeleteById(@Param("id") Long id);

    @Query("SELECT b FROM BrandJpaEntity b WHERE b.status = 1 ORDER BY b.name ASC")
    List<BrandJpaEntity> findAllActive();
}
