package com.stockflow.inventory.domain.exception;

public class InsufficientStockException extends RuntimeException {

	public InsufficientStockException() {
		super("Movement would make stock negative");
	}
}
