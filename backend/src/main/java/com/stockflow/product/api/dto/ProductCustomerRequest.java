package com.stockflow.product.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductCustomerRequest(
	@NotNull UUID customerId,
	@Size(max = 100) String customerSku,
	@DecimalMin("0") BigDecimal sellingPrice,
	@PositiveOrZero BigDecimal minimumOrderQuantity) {
}
