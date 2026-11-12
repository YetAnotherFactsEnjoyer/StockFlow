package com.stockflow.product.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProductRequest(
    @NotBlank @Size(max = 255) String name,
    @Size(max = 100) String sku,
    @Size(max = 2000) String description,
    @NotBlank String type,
    @NotBlank String stockUnit,
    @Size(max = 80) String customStockUnit,
    boolean active) {
}
