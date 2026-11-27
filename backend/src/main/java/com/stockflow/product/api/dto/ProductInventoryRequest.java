package com.stockflow.product.api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

public record ProductInventoryRequest(
	@DecimalMin("0") BigDecimal initialQuantity,
	@DecimalMin("0") BigDecimal reorderLevel,
	@Size(max = 128) String barcode) {
}
