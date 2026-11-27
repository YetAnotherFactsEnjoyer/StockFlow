package com.stockflow.inventory.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.stockflow.inventory.domain.exception.InsufficientStockException;
import com.stockflow.product.domain.Product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "stock_balances")
public class StockBalance {

	@Id
	private UUID productId;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@MapsId
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@Column(name = "quantity", nullable = false, precision = 19, scale = 4)
	private BigDecimal quantity = BigDecimal.ZERO;

	@LastModifiedDate
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@Version
	private long version;

	protected StockBalance() {
	}

	public StockBalance(Product product) {
		this.product = product;
		this.quantity = BigDecimal.ZERO;
	}

	public void apply(BigDecimal delta) {
		BigDecimal next = quantity.add(delta);

		if (next.signum() < 0) {
			throw new InsufficientStockException();
		}

		quantity = next;
	}

	public UUID getProductId() {
		return productId;
	}

	public Product getProduct() {
		return product;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
