package com.stockflow.product.application;

import java.util.Locale;
import java.util.UUID;

import com.stockflow.product.api.dto.ProductRequest;
import com.stockflow.product.api.dto.UpdateProductRequest;
import com.stockflow.product.domain.Product;
import com.stockflow.product.domain.ProductType;
import com.stockflow.product.domain.StockUnit;
import com.stockflow.product.domain.exception.ProductNotFoundException;
import com.stockflow.product.domain.exception.ProductSkuConflictException;
import com.stockflow.product.persistence.ProductRepository;
import com.stockflow.workspace.domain.Workspace;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

  private final ProductRepository productRepository;
  private final ProductAccessService accessService;

  public ProductService(
      ProductRepository productRepository,
      ProductAccessService accessService) {
    this.productRepository = productRepository;
    this.accessService = accessService;
  }

  @Transactional
  public Product create(UUID workspaceId, UUID actorId, ProductRequest request) {
    Workspace workspace = accessService.requireWritableWorkspace(workspaceId, actorId);
    String name = requireName(request.name());
    String sku = optionalText(request.sku());
    ensureSkuAvailable(workspaceId, sku, null);
    ProductType type = parseEnum(ProductType.class, request.type(), "type");
    StockUnit unit = parseEnum(StockUnit.class, request.stockUnit(), "stockUnit");
    String customUnit = normalizeCustomUnit(unit, request.customStockUnit());

    return productRepository.save(new Product(
        workspace, name, sku, optionalText(request.description()),
        type, unit, customUnit));
  }

  @Transactional(readOnly = true)
  public Page<Product> list(UUID workspaceId, UUID actorId, int page, int size) {
    accessService.requireReadableWorkspace(workspaceId, actorId);
    if (page < 0 || size < 1 || size > 100) {
      throw new IllegalArgumentException("page must be >= 0 and size between 1 and 100");
    }
    return productRepository.findAllByWorkspace_Id(
        workspaceId, PageRequest.of(page, size, Sort.by("createdAt").descending()
            .and(Sort.by("id").descending())));
  }

  @Transactional(readOnly = true)
  public Product get(UUID workspaceId, UUID actorId, UUID productId) {
    accessService.requireReadableWorkspace(workspaceId, actorId);
    return findProduct(workspaceId, productId);
  }

  @Transactional
  public Product update(
      UUID workspaceId, UUID actorId, UUID productId, UpdateProductRequest request) {
    accessService.requireWritableWorkspace(workspaceId, actorId);
    Product product = findProduct(workspaceId, productId);
    String name = requireName(request.name());
    String sku = optionalText(request.sku());
    ensureSkuAvailable(workspaceId, sku, productId);
    ProductType type = parseEnum(ProductType.class, request.type(), "type");
    StockUnit unit = parseEnum(StockUnit.class, request.stockUnit(), "stockUnit");
    String customUnit = normalizeCustomUnit(unit, request.customStockUnit());

    product.changeDetails(name, sku, optionalText(request.description()), type, unit, customUnit);
    product.setActive(request.active());
    return product;
  }

  private Product findProduct(UUID workspaceId, UUID productId) {
    return productRepository.findByIdAndWorkspace_Id(productId, workspaceId)
        .orElseThrow(ProductNotFoundException::new);
  }

  private void ensureSkuAvailable(UUID workspaceId, String sku, UUID excludedId) {
    if (sku == null) {
      return;
    }
    boolean exists = excludedId == null
        ? productRepository.existsByWorkspace_IdAndSkuIgnoreCase(workspaceId, sku)
        : productRepository.existsByWorkspace_IdAndSkuIgnoreCaseAndIdNot(
            workspaceId, sku, excludedId);
    if (exists) {
      throw new ProductSkuConflictException();
    }
  }

  private String requireName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Product name must not be blank");
    }
    String normalized = name.strip();
    if (normalized.length() > 255) {
      throw new IllegalArgumentException("Product name is too long");
    }
    return normalized;
  }

  private String optionalText(String text) {
    return text == null || text.isBlank() ? null : text.strip();
  }

  private String normalizeCustomUnit(StockUnit unit, String customUnit) {
    String normalized = optionalText(customUnit);
    if (unit == StockUnit.CUSTOM && normalized == null) {
      throw new IllegalArgumentException("customStockUnit is required for custom unit");
    }
    if (unit != StockUnit.CUSTOM && normalized != null) {
      throw new IllegalArgumentException("customStockUnit is only allowed for custom unit");
    }
    return normalized;
  }

  private <T extends Enum<T>> T parseEnum(Class<T> type, String raw, String field) {
    try {
      return Enum.valueOf(type, raw.strip().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException | NullPointerException exception) {
      throw new IllegalArgumentException("Invalid " + field + " value");
    }
  }
}
