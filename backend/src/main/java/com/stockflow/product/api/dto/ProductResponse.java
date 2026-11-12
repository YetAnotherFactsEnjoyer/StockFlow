package com.stockflow.product.api.dto;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import com.stockflow.product.domain.Product;

public record ProductResponse(
    UUID id,
    String name,
    String sku,
    String description,
    String type,
    String stockUnit,
    String customStockUnit,
    boolean active,
    Instant createdAt,
    Instant updatedAt) {
  public static ProductResponse from(Product product) {
    return new ProductResponse(
        product.getId(),
        product.getName(),
        product.getSku(),
        product.getDescription(),
        product.getType().name().toLowerCase(Locale.ROOT),
        product.getStockUnit().name().toLowerCase(Locale.ROOT),
        product.getCustomStockUnit(),
        product.isActive(),
        product.getCreatedAt(),
        product.getUpdatedAt());
  }
}
