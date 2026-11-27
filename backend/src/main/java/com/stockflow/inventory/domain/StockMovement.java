package com.stockflow.inventory.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.stockflow.identity.domain.User;
import com.stockflow.product.domain.Product;
import com.stockflow.workspace.domain.Workspace;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "stock_movements")
public class StockMovement {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "workspace_id", nullable = false)
	private Workspace workspace;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "actor_id", nullable = false)
	private User actor;

	@Enumerated(EnumType.STRING)
	@Column(name = "movement_type", nullable = false, length = 16)
	private MovementType type;

	@Column(name = "quantity_delta", nullable = false, precision = 19, scale = 4)
	private BigDecimal quantityDelta;

	@Column(length = 255)
	private String reference;

	@Column(length = 1000)
	private String note;

	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected StockMovement() {
	}

	public StockMovement(Workspace workspace, Product product, User actor, MovementType type, BigDecimal quantityDelta, String reference, String note) {
		this.workspace = workspace;
		this.product = product;
		this.actor = actor;
		this.type = type;
		this.quantityDelta = quantityDelta;
		this.reference = reference;
		this.note = note;
	}

	public UUID getId() {
		return id;
	}

	public Workspace getWorkspace() {
		return workspace;
	}

	public Product getProduct() {
		return product;
	}

	public User getActor() {
		return actor;
	}

	public MovementType getType() {
		return type;
	}

	public BigDecimal getQuantityDelta() {
		return quantityDelta;
	}

	public String getReference() {
		return reference;
	}

	public String getNote() {
		return note;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
