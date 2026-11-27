package com.stockflow.supplier.domain.exception;

public class SupplierNotFoundException extends RuntimeException {

	public SupplierNotFoundException() {
		super("Supplier not found");
	}
}
