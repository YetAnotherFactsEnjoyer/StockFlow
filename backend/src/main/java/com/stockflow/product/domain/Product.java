package com.stockflow.product.domain;

import java.time.Instant;
import java.util.UUID;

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
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "products")
public class Product {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "workspace_id", nullable = false)
  private Workspace workspace;

  @Column(nullable = false, length = 255)
  private String name;

  @Column(length = 100)
  private String sku;

  @Column(length = 2000)
  private String description;

  @Enumerated(EnumType.STRING)
  @Column(name = "product_type", nullable = false, length = 32)
  private ProductType type;

  @Enumerated(EnumType.STRING)
  @Column(name = "stock_unit", nullable = false, length = 32)
  private StockUnit stockUnit;

  @Column(name = "custom_stock_unit", length = 80)
  private String customStockUnit;

  @Column(nullable = false)
  private boolean active = true;

  @CreatedDate
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @LastModifiedDate
  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected Product() {
  }

  public Product(
      Workspace workspace,
      String name,
      String sku,
      String description,
      ProductType type,
      StockUnit stockUnit,
      String customStockUnit) {
    this.workspace = workspace;
    changeDetails(name, sku, description, type, stockUnit, customStockUnit);
  }

  public void changeDetails(
      String name,
      String sku,
      String description,
      ProductType type,
      StockUnit stockUnit,
      String customStockUnit) {
    this.name = name;
    this.sku = sku;
    this.description = description;
    this.type = type;
    this.stockUnit = stockUnit;
    this.customStockUnit = customStockUnit;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  public UUID getId() {
    return id;
  }

  public Workspace getWorkspace() {
    return workspace;
  }

  public String getName() {
    return name;
  }

  public String getSku() {
    return sku;
  }

  public String getDescription() {
    return description;
  }

  public ProductType getType() {
    return type;
  }

  public StockUnit getStockUnit() {
    return stockUnit;
  }

  public String getCustomStockUnit() {
    return customStockUnit;
  }

  public boolean isActive() {
    return active;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
