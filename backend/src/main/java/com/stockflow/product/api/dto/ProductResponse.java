package com.stockflow.product.api.dto;

import java.time.Instant;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.List;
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
    BigDecimal stockQuantity,
    BigDecimal reorderLevel,
    String barcode,
    String availability,
    BigDecimal defaultSellingPrice,
    List<ProductSupplierResponse> suppliers,
    List<ProductCustomerResponse> customers,
    boolean active,
    Instant createdAt,
    Instant updatedAt) {

  public static ProductResponse from(Product product, BigDecimal stockQuantity) {
    return new ProductResponse(
        product.getId(),
        product.getName(),
        product.getSku(),
        product.getDescription(),
        product.getType().name().toLowerCase(Locale.ROOT),
        product.getStockUnit().name().toLowerCase(Locale.ROOT),
        product.getCustomStockUnit(),
        stockQuantity,
        product.getReorderLevel(),
        product.getBarcode(),
        product.getAvailability().name().toLowerCase(Locale.ROOT),
        product.getDefaultSellingPrice(),
        product.getSupplierLinks().stream()
            .map(ProductSupplierResponse::from)
            .toList(),
        product.getCustomerLinks().stream()
            .map(ProductCustomerResponse::from)
            .toList(),
        product.isActive(),
        product.getCreatedAt(),
        product.getUpdatedAt());
  }

  public record ProductSupplierResponse(
      UUID id,
      UUID supplierId,
      String supplierSku,
      BigDecimal purchasePrice,
      BigDecimal minimumOrderQuantity,
      Integer leadTimeDays,
      boolean preferred) {

    public static ProductSupplierResponse from(com.stockflow.product.domain.ProductSupplier link) {
      return new ProductSupplierResponse(link.getId(), link.getSupplierId(), link.getSupplierSku(),
          link.getPurchasePrice(), link.getMinimumOrderQuantity(), link.getLeadTimeDays(),
          link.isPreferred());
    }
  }

  public record ProductCustomerResponse(
      UUID id,
      UUID customerId,
      String customerSku,
      BigDecimal sellingPrice,
      BigDecimal minimumOrderQuantity) {

    public static ProductCustomerResponse from(com.stockflow.product.domain.ProductCustomer link) {
      return new ProductCustomerResponse(link.getId(), link.getCustomerId(), link.getCustomerSku(),
          link.getSellingPrice(), link.getMinimumOrderQuantity());
    }
  }
}
