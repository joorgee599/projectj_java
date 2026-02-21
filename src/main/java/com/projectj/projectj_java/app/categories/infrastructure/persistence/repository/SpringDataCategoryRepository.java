package com.projectj.projectj_java.app.categories.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.categories.infrastructure.persistence.entity.CategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataCategoryRepository extends JpaRepository<CategoryJpaEntity, Long> {
}
