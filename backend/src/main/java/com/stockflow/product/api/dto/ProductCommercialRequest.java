package com.stockflow.product.api.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

public record ProductCommercialRequest(
	@NotBlank String availability,
	@DecimalMin("0") BigDecimal defaultSellingPrice,
	List<@Valid ProductCustomerRequest> customers) {
}
