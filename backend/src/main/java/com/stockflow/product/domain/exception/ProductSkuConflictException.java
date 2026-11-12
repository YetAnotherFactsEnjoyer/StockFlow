package com.stockflow.product.domain.exception;

public class ProductSkuConflictException extends RuntimeException {
  public ProductSkuConflictException() {
    super("SKU is already used in this workspace");
  }
}
