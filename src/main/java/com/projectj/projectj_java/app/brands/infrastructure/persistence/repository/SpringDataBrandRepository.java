package com.projectj.projectj_java.app.brands.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.brands.infrastructure.persistence.entity.BrandJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataBrandRepository extends JpaRepository<BrandJpaEntity, Long> {
}
