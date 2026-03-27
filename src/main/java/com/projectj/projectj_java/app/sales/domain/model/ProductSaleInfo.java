package com.projectj.projectj_java.app.sales.domain.model;

import java.math.BigDecimal;

/**
 * Sales module's own view of a Product — only the fields sales needs.
 * Decoupled from the products module's domain model.
 */
public record ProductSaleInfo(Long id, String name, BigDecimal price, Integer stock) {}
