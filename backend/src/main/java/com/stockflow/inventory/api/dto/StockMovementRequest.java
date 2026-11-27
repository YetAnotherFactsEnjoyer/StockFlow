package com.stockflow.inventory.api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StockMovementRequest(
	@NotBlank String type,
	@NotNull @DecimalMin(value = "-999999999999999.9999")
	@DecimalMax(value = "999999999999999.9999") BigDecimal quantity,
	@Size(max = 255) String reference,
	@Size(max = 1000) String note) {
}
