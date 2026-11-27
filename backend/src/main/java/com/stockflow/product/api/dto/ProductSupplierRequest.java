package com.stockflow.product.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductSupplierRequest(
	@NotNull UUID supplierId,
	@Size(max = 100) String supplierSku,
	@DecimalMin("0") BigDecimal purchasePrice,
	@PositiveOrZero BigDecimal minimumOrderQuantity,
	@PositiveOrZero Integer leadTimeDays,
	boolean preferred) {
}
