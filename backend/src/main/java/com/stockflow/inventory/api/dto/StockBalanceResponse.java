package com.stockflow.inventory.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.stockflow.inventory.application.StockSnapshot;

public record StockBalanceResponse(
	UUID productId,
	String productName,
	String sku,
	String stockUnit,
	BigDecimal quantity,
	Instant updatedAt) {

	public static StockBalanceResponse from(StockSnapshot snapshot) {
		return new StockBalanceResponse(snapshot.productId(), snapshot.productName(), snapshot.sku(),
			snapshot.stockUnit(), snapshot.quantity(), snapshot.updatedAt());
	}
}
