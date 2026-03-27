package com.projectj.projectj_java.app.sales.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.sales.domain.model.SaleStatus;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.entity.SaleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataSaleRepository extends JpaRepository<SaleEntity, Long> {
    List<SaleEntity> findByClientId(Long clientId);
    Optional<SaleEntity> findFirstByClientIdAndStatus(Long clientId, SaleStatus status);
}
