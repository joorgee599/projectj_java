package com.projectj.projectj_java.app.sales.domain.port.out;

import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface SaleRepositoryPort {
    Page<Sale> findAll(Pageable pageable);
    List<Sale> findAll();
    Optional<Sale> findById(Long id);
    List<Sale> findByClientId(Long clientId);
    Optional<Sale> findFirstByClientIdAndStatus(Long clientId, SaleStatus status);
    Sale save(Sale sale);
    void deleteById(Long id);
}
