package com.stockflow.product.domain;

import java.math.BigDecimal;
import java.util.UUID;

import com.stockflow.supplier.domain.Supplier;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "product_suppliers")
public class ProductSupplier {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "supplier_id", nullable = false)
	private Supplier supplier;

	@Column(name = "supplier_sku", length = 100)
	private String supplierSku;

	@Column(name = "purchase_price", precision = 19, scale = 4)
	private BigDecimal purchasePrice;

	@Column(name = "minimum_order_quantity", precision = 19, scale = 4)
	private BigDecimal minimumOrderQuantity;

	@Column(name = "lead_time_days")
	private Integer leadTimeDays;

	@Column(nullable = false)
	private boolean preferred;

	protected ProductSupplier() {
	}

	public ProductSupplier(Supplier supplier, String supplierSku, BigDecimal purchasePrice,
		BigDecimal minimumOrderQuantity, Integer leadTimeDays, boolean preferred) {
		this.supplier = supplier;
		this.supplierSku = supplierSku;
		this.purchasePrice = purchasePrice;
		this.minimumOrderQuantity = minimumOrderQuantity;
		this.leadTimeDays = leadTimeDays;
		this.preferred = preferred;
	}

	void setProduct(Product product) {
		this.product = product;
	}

	public UUID getId() {
		return id;
	}

	public UUID getSupplierId() {
		return supplier.getId();
	}

	public String getSupplierSku() {
		return supplierSku;
	}

	public BigDecimal getPurchasePrice() {
		return purchasePrice;
	}

	public BigDecimal getMinimumOrderQuantity() {
		return minimumOrderQuantity;
	}

	public Integer getLeadTimeDays() {
		return leadTimeDays;
	}

	public boolean isPreferred() {
		return preferred;
	}
}
