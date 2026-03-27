package com.projectj.projectj_java.app.sales.domain.port.out;

import com.projectj.projectj_java.app.sales.domain.model.SaleDetail;

import java.util.List;
import java.util.Optional;

public interface SaleDetailRepositoryPort {
    List<SaleDetail> findBySaleId(Long saleId);
    Optional<SaleDetail> findById(Long id);
    SaleDetail save(SaleDetail detail);
    void saveAll(List<SaleDetail> details);
    void deleteById(Long id);
    void deleteBySaleId(Long saleId);
}
