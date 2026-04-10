package com.projectj.projectj_java.app.categories.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.categories.infrastructure.persistence.entity.CategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataCategoryRepository extends JpaRepository<CategoryJpaEntity, Long> {
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);

    @Modifying
    @Query("UPDATE CategoryJpaEntity c SET c.deletedAt = CURRENT_TIMESTAMP WHERE c.id = :id")
    void softDeleteById(@Param("id") Long id);

    @Query("SELECT c FROM CategoryJpaEntity c WHERE c.status = 1 ORDER BY c.name ASC")
    List<CategoryJpaEntity> findAllActive();
}
