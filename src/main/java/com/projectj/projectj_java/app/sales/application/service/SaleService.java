package com.projectj.projectj_java.app.sales.application.service;

import com.projectj.projectj_java.app.sales.application.usecase.SaleUseCase;
import com.projectj.projectj_java.app.sales.domain.exception.SaleException;
import com.projectj.projectj_java.app.sales.domain.exception.SaleExceptionMessages;
import com.projectj.projectj_java.app.sales.domain.model.PaymentMethod;
import com.projectj.projectj_java.app.sales.domain.model.ProductSaleInfo;
import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleDetail;
import com.projectj.projectj_java.app.sales.domain.model.SaleStatus;
import com.projectj.projectj_java.app.sales.domain.port.out.ProductPort;
import com.projectj.projectj_java.app.sales.domain.port.out.SaleDetailRepositoryPort;
import com.projectj.projectj_java.app.sales.domain.port.out.SaleRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SaleService implements SaleUseCase {

    private final SaleRepositoryPort saleRepositoryPort;
    private final SaleDetailRepositoryPort saleDetailRepositoryPort;
    private final ProductPort productPort;

    @Override
    public Page<Sale> getAll(Pageable pageable) {
        Page<Sale> page = saleRepositoryPort.findAll(pageable);
        page.getContent().forEach(s -> s.setDetails(saleDetailRepositoryPort.findBySaleId(s.getId())));
        return page;
    }

    @Override
    public List<Sale> getAll() {
        List<Sale> sales = saleRepositoryPort.findAll();
        sales.forEach(s -> s.setDetails(saleDetailRepositoryPort.findBySaleId(s.getId())));
        return sales;
    }

    @Override
    public Sale getById(Long id) {
        Sale sale = findSaleOrThrow(id);
        sale.setDetails(saleDetailRepositoryPort.findBySaleId(id));
        return sale;
    }

    @Override
    public List<Sale> getByClientId(Long clientId) {
        List<Sale> sales = saleRepositoryPort.findByClientId(clientId);
        sales.forEach(s -> s.setDetails(saleDetailRepositoryPort.findBySaleId(s.getId())));
        return sales;
    }

    @Override
    @Transactional
    public Sale create(Sale sale) {
        sale.setPaymentMethod(normalizePaymentMethod(sale.getPaymentMethod()));
        sale.setStatus(SaleStatus.PENDING);
        sale.setTotalAmount(BigDecimal.ZERO);
        Sale saved = saleRepositoryPort.save(sale);

        if (sale.getDetails() != null && !sale.getDetails().isEmpty()) {
            List<SaleDetail> processed = buildDetails(saved.getId(), sale.getDetails());
            saleDetailRepositoryPort.saveAll(processed);
            return refreshTotalAndReturn(saved);
        }

        saved.setDetails(new ArrayList<>());
        return saved;
    }

    @Override
    @Transactional
    public Sale update(Long id, Sale sale) {
        Sale existing = findSaleOrThrow(id);
        assertPending(existing);

        if (sale.getClientId() != null) existing.setClientId(sale.getClientId());
        if (sale.getUserId() != null) existing.setUserId(sale.getUserId());
        if (sale.getPaymentMethod() != null) existing.setPaymentMethod(normalizePaymentMethod(sale.getPaymentMethod()));
        if (sale.getDescription() != null) existing.setDescription(sale.getDescription());

        if (sale.getDetails() != null && !sale.getDetails().isEmpty()) {
            saleDetailRepositoryPort.deleteBySaleId(id);
            List<SaleDetail> processed = buildDetails(id, sale.getDetails());
            saleDetailRepositoryPort.saveAll(processed);
        }

        existing.setId(id);
        saleRepositoryPort.save(existing);
        return refreshTotalAndReturn(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Sale existing = findSaleOrThrow(id);
        assertPending(existing);
        saleDetailRepositoryPort.deleteBySaleId(id);
        saleRepositoryPort.deleteById(id);
    }

    @Override
    @Transactional
    public Sale confirm(Long id) {
        Sale sale = findSaleOrThrow(id);

        if (sale.getStatus() == SaleStatus.CONFIRMED) {
            throw new SaleException(HttpStatus.BAD_REQUEST, SaleExceptionMessages.SALE_ALREADY_CONFIRMED.getMessage());
        }
        if (sale.getStatus() == SaleStatus.CANCELLED) {
            throw new SaleException(HttpStatus.BAD_REQUEST, SaleExceptionMessages.SALE_ALREADY_CANCELLED.getMessage());
        }

        List<SaleDetail> details = saleDetailRepositoryPort.findBySaleId(id);
        if (details.isEmpty()) {
            throw new SaleException(HttpStatus.BAD_REQUEST, SaleExceptionMessages.CART_EMPTY.getMessage());
        }

        // Validate all items have sufficient stock before applying any change
        for (SaleDetail detail : details) {
            ProductSaleInfo product = findProductOrThrow(detail.getProductId());
            if (product.stock() == null || product.stock() < detail.getQuantity()) {
                throw new SaleException(HttpStatus.BAD_REQUEST,
                        SaleExceptionMessages.INSUFFICIENT_STOCK.getMessage() + product.name());
            }
        }

        // Apply stock deductions
        for (SaleDetail detail : details) {
            ProductSaleInfo product = findProductOrThrow(detail.getProductId());
            productPort.updateStock(detail.getProductId(), product.stock() - detail.getQuantity());
        }

        sale.setStatus(SaleStatus.CONFIRMED);
        Sale saved = saleRepositoryPort.save(sale);
        saved.setDetails(details);
        return saved;
    }

    private String normalizePaymentMethod(String paymentMethod) {
        if (paymentMethod == null) {
            return null;
        }

        if (paymentMethod.isBlank()) {
            return null;
        }

        try {
            return PaymentMethod.fromValue(paymentMethod).name();
        } catch (IllegalArgumentException ex) {
            throw new SaleException(
                    HttpStatus.BAD_REQUEST,
                    SaleExceptionMessages.INVALID_PAYMENT_METHOD.getMessage() + paymentMethod
            );
        }
    }

    @Override
    @Transactional
    public Sale cancel(Long id) {
        Sale sale = findSaleOrThrow(id);

        if (sale.getStatus() == SaleStatus.CANCELLED) {
            throw new SaleException(HttpStatus.BAD_REQUEST, SaleExceptionMessages.SALE_ALREADY_CANCELLED.getMessage());
        }

        List<SaleDetail> details = saleDetailRepositoryPort.findBySaleId(id);

        // If was confirmed, reverse stock
        if (sale.getStatus() == SaleStatus.CONFIRMED) {
            for (SaleDetail detail : details) {
                ProductSaleInfo product = findProductOrThrow(detail.getProductId());
                int restored = (product.stock() == null ? 0 : product.stock()) + detail.getQuantity();
                productPort.updateStock(detail.getProductId(), restored);
            }
        }

        sale.setStatus(SaleStatus.CANCELLED);
        Sale saved = saleRepositoryPort.save(sale);
        saved.setDetails(details);
        return saved;
    }

    @Override
    public Optional<Sale> getCurrentCart(Long clientId) {
        Optional<Sale> existing = saleRepositoryPort.findFirstByClientIdAndStatus(clientId, SaleStatus.PENDING);
        existing.ifPresent(cart -> cart.setDetails(saleDetailRepositoryPort.findBySaleId(cart.getId())));
        return existing;
    }

    @Override
    @Transactional
    public Sale getOrCreateCart(Long clientId, Long userId) {
        Optional<Sale> existing = saleRepositoryPort.findFirstByClientIdAndStatus(clientId, SaleStatus.PENDING);
        if (existing.isPresent()) {
            Sale cart = existing.get();
            cart.setDetails(saleDetailRepositoryPort.findBySaleId(cart.getId()));
            return cart;
        }

        Sale newCart = Sale.builder()
                .clientId(clientId)
                .userId(userId)
                .status(SaleStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();
        Sale saved = saleRepositoryPort.save(newCart);
        saved.setDetails(new ArrayList<>());
        return saved;
    }

    @Override
    @Transactional
    public Sale addItem(Long saleId, SaleDetail detail) {
        Sale sale = findSaleOrThrow(saleId);
        assertPending(sale);

        ProductSaleInfo product = findProductOrThrow(detail.getProductId());

        // If product already in cart, increment quantity
        List<SaleDetail> existingDetails = saleDetailRepositoryPort.findBySaleId(saleId);
        Optional<SaleDetail> existingItem = existingDetails.stream()
                .filter(d -> d.getProductId().equals(detail.getProductId()))
                .findFirst();

        if (existingItem.isPresent()) {
            SaleDetail d = existingItem.get();
            d.setQuantity(d.getQuantity() + detail.getQuantity());
            d.setSubtotal(d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity())));
            saleDetailRepositoryPort.save(d);
        } else {
            detail.setSaleId(saleId);
            detail.setUnitPrice(product.price());
            detail.setSubtotal(product.price().multiply(BigDecimal.valueOf(detail.getQuantity())));
            saleDetailRepositoryPort.save(detail);
        }

        return refreshTotalAndReturn(sale);
    }

    @Override
    @Transactional
    public Sale updateItem(Long saleId, Long detailId, Integer quantity) {
        Sale sale = findSaleOrThrow(saleId);
        assertPending(sale);

        SaleDetail detail = saleDetailRepositoryPort.findById(detailId)
                .orElseThrow(() -> new SaleException(HttpStatus.NOT_FOUND,
                        SaleExceptionMessages.SALE_DETAIL_NOT_FOUND.getMessage() + detailId));

        if (quantity <= 0) {
            saleDetailRepositoryPort.deleteById(detailId);
        } else {
            detail.setQuantity(quantity);
            detail.setSubtotal(detail.getUnitPrice().multiply(BigDecimal.valueOf(quantity)));
            saleDetailRepositoryPort.save(detail);
        }

        return refreshTotalAndReturn(sale);
    }

    @Override
    @Transactional
    public Sale removeItem(Long saleId, Long detailId) {
        Sale sale = findSaleOrThrow(saleId);
        assertPending(sale);

        saleDetailRepositoryPort.findById(detailId)
                .orElseThrow(() -> new SaleException(HttpStatus.NOT_FOUND,
                        SaleExceptionMessages.SALE_DETAIL_NOT_FOUND.getMessage() + detailId));

        saleDetailRepositoryPort.deleteById(detailId);
        return refreshTotalAndReturn(sale);
    }

    // ---- private helpers ----

    private Sale findSaleOrThrow(Long id) {
        return saleRepositoryPort.findById(id)
                .orElseThrow(() -> new SaleException(HttpStatus.NOT_FOUND,
                        SaleExceptionMessages.SALE_NOT_FOUND.getMessage()));
    }

    private ProductSaleInfo findProductOrThrow(Long productId) {
        return productPort.findById(productId)
                .orElseThrow(() -> new SaleException(HttpStatus.NOT_FOUND,
                        SaleExceptionMessages.PRODUCT_NOT_FOUND.getMessage() + productId));
    }

    private void assertPending(Sale sale) {
        if (sale.getStatus() != SaleStatus.PENDING) {
            throw new SaleException(HttpStatus.BAD_REQUEST,
                    SaleExceptionMessages.SALE_NOT_PENDING.getMessage());
        }
    }

    private List<SaleDetail> buildDetails(Long saleId, List<SaleDetail> details) {
        List<SaleDetail> result = new ArrayList<>();
        for (SaleDetail d : details) {
            ProductSaleInfo product = findProductOrThrow(d.getProductId());
            d.setSaleId(saleId);
            d.setUnitPrice(product.price());
            d.setSubtotal(product.price().multiply(BigDecimal.valueOf(d.getQuantity())));
            result.add(d);
        }
        return result;
    }

    private Sale refreshTotalAndReturn(Sale sale) {
        List<SaleDetail> details = saleDetailRepositoryPort.findBySaleId(sale.getId());
        BigDecimal total = details.stream()
                .map(SaleDetail::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        sale.setTotalAmount(total);
        Sale updated = saleRepositoryPort.save(sale);
        updated.setDetails(details);
        return updated;
    }
}
