package com.stockflow.customer.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
	@NotBlank @Size(max = 255) String name,
	@NotNull String type,
	@Size(max = 255) String contactName,
	@Email @Size(max = 255) String email,
	@Size(max = 64) String phone,
	boolean active) {
}
