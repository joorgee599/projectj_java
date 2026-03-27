package com.projectj.projectj_java.app.sales.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Sale {
    private Long id;
    private Long clientId;
    private Long userId;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private String description;
    private SaleStatus status;
    private List<SaleDetail> details;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
