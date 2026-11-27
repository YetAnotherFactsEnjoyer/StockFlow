package com.stockflow.supplier.api.dto;

import java.util.UUID;

import com.stockflow.supplier.domain.Supplier;

public record SupplierResponse(
	UUID id,
	String name,
	String contactName,
	String email,
	String phone,
	boolean active) {

	public static SupplierResponse from(Supplier supplier) {
		return new SupplierResponse(
			supplier.getId(),
			supplier.getName(),
			supplier.getContactName(),
			supplier.getEmail(),
			supplier.getPhone(),
			supplier.isActive());
	}
}
