package com.stockflow.product.api.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record UpdateProductRequest(
  @NotNull @Valid ProductDetailsRequest details,
  @Valid ProductInventoryRequest inventory,
  List<@Valid ProductSupplierRequest> suppliers,
  @Valid ProductCommercialRequest commercial,
  boolean active) {
}
