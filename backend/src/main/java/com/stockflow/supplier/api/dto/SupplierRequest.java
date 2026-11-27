package com.stockflow.supplier.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupplierRequest(
	@NotBlank @Size(max = 255) String name,
	@Size(max = 255) String contactName,
	@Email @Size(max = 255) String email,
	@Size(max = 64) String phone,
	boolean active) {
}
