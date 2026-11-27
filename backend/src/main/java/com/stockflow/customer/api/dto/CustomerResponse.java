package com.stockflow.customer.api.dto;

import java.util.Locale;
import java.util.UUID;

import com.stockflow.customer.domain.Customer;

public record CustomerResponse(
	UUID id,
	String name,
	String type,
	String contactName,
	String email,
	String phone,
	boolean active) {

	public static CustomerResponse from(Customer customer) {
		return new CustomerResponse(
			customer.getId(),
			customer.getName(),
			customer.getType().name().toLowerCase(Locale.ROOT),
			customer.getContactName(),
			customer.getEmail(),
			customer.getPhone(),
			customer.isActive());
	}
}
