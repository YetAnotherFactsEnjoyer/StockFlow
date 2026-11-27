package com.stockflow.inventory.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import com.stockflow.product.domain.Product;

public record StockSnapshot(
	UUID productId,
	String productName,
	String sku,
	String stockUnit,
	BigDecimal quantity,
	Instant updatedAt) {

	public static StockSnapshot from(Product product, BigDecimal quantity, Instant updatedAt) {
		return new StockSnapshot(product.getId(), product.getName(), product.getSku(),
			product.getStockUnit().name().toLowerCase(Locale.ROOT), quantity, updatedAt);
	}
}
