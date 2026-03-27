package com.projectj.projectj_java.app.sales.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSaleRequest {

    private Long clientId;

    @NotNull(message = "User ID is required")
    private Long userId;

    private String paymentMethod;

    private String description;

    @Valid
    private List<SaleDetailRequest> details;
}
