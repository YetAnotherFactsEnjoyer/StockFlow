package com.stockflow.inventory.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import com.stockflow.inventory.domain.StockMovement;

public record StockMovementResponse(
	UUID id,
	UUID productId,
	String type,
	BigDecimal quantityDelta,
	String reference,
	String note,
	UUID actorId,
	Instant createdAt) {

	public static StockMovementResponse from(StockMovement movement) {
		return new StockMovementResponse(
			movement.getId(),
			movement.getProduct().getId(),
			movement.getType().name().toLowerCase(Locale.ROOT),
			movement.getQuantityDelta(),
			movement.getReference(),
			movement.getNote(),
			movement.getActor().getId(),
			movement.getCreatedAt());
	}
}
