package com.projectj.projectj_java.app.sales.application.usecase;

import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface SaleUseCase {
    Page<Sale> getAll(Pageable pageable);
    List<Sale> getAll();
    Sale getById(Long id);
    List<Sale> getByClientId(Long clientId);
    Sale create(Sale sale);
    Sale update(Long id, Sale sale);
    void delete(Long id);
    Sale confirm(Long id);
    Sale cancel(Long id);
    // Cart operations
    Optional<Sale> getCurrentCart(Long clientId);
    Sale getOrCreateCart(Long clientId, Long userId);
    Sale addItem(Long saleId, SaleDetail detail);
    Sale updateItem(Long saleId, Long detailId, Integer quantity);
    Sale removeItem(Long saleId, Long detailId);
}
