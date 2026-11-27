package com.stockflow.product.domain;

import java.math.BigDecimal;
import java.util.UUID;

import com.stockflow.customer.domain.Customer;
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
@Table(name = "product_customers")
public class ProductCustomer {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@Column(name = "customer_sku", length = 100)
	private String customerSku;

	@Column(name = "selling_price", precision = 19, scale = 4)
	private BigDecimal sellingPrice;

	@Column(name = "minimum_order_quantity", precision = 19, scale = 4)
	private BigDecimal minimumOrderQuantity;

	protected ProductCustomer() {
	}

	public ProductCustomer(Customer customer, String customerSku, BigDecimal sellingPrice,
		BigDecimal minimumOrderQuantity) {
		this.customer = customer;
		this.customerSku = customerSku;
		this.sellingPrice = sellingPrice;
		this.minimumOrderQuantity = minimumOrderQuantity;
	}

	void setProduct(Product product) {
		this.product = product;
	}

	public UUID getId() {
		return id;
	}

	public UUID getCustomerId() {
		return customer.getId();
	}

	public String getCustomerSku() {
		return customerSku;
	}

	public BigDecimal getSellingPrice() {
		return sellingPrice;
	}

	public BigDecimal getMinimumOrderQuantity() {
		return minimumOrderQuantity;
	}
}
