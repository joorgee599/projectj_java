package com.projectj.projectj_java.app.sales.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.sales.infrastructure.persistence.entity.SaleDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataSaleDetailRepository extends JpaRepository<SaleDetailEntity, Long> {
    List<SaleDetailEntity> findBySaleId(Long saleId);
    void deleteBySaleId(Long saleId);
}
