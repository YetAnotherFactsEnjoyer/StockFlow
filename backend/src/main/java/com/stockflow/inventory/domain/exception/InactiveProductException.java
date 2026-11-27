package com.stockflow.inventory.domain.exception;

public class InactiveProductException extends RuntimeException {

	public InactiveProductException() {
		super("Inactive products cannot receive stock movements");
	}
}
