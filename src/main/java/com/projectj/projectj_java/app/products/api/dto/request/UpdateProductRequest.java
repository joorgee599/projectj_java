package com.projectj.projectj_java.app.products.api.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import org.springframework.util.StringUtils;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProductRequest {

    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @Size(min = 1, max = 50, message = "Code must be between 1 and 50 characters")
    private String code;

    @Positive(message = "Price must be positive")
    private BigDecimal price;

    private String image;
    private Long categoryId;
    private Long brandId;
    private Integer status;
    private Integer minStock;
    private Integer maxStock;

    public void normalize() {
        this.name        = trimToNull(this.name);
        this.description = trimToNull(this.description);
        this.code        = trimToNull(this.code);
        this.image       = trimToNull(this.image);
    }

    private static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
