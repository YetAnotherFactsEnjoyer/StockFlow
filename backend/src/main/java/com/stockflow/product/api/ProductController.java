package com.stockflow.product.api;

import java.net.URI;
import java.util.UUID;

import com.stockflow.product.api.dto.ProductRequest;
import com.stockflow.product.api.dto.ProductResponse;
import com.stockflow.product.api.dto.UpdateProductRequest;
import com.stockflow.product.application.ProductService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/products")
public class ProductController {

  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @PostMapping
  public ResponseEntity<ProductResponse> create(
      @PathVariable UUID workspaceId,
      @Valid @RequestBody ProductRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    UUID actorId = UUID.fromString(jwt.getSubject());
    ProductResponse response = productService.create(workspaceId, actorId, request);
    return ResponseEntity.created(URI.create(
        "/api/v1/workspaces/" + workspaceId + "/products/" + response.id())).body(response);
  }

  @GetMapping
  public Page<ProductResponse> list(
      @PathVariable UUID workspaceId,
      @AuthenticationPrincipal Jwt jwt,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    UUID actorId = UUID.fromString(jwt.getSubject());
    return productService.list(workspaceId, actorId, page, size);
  }

  @GetMapping("/{productId}")
  public ProductResponse get(
      @PathVariable UUID workspaceId,
      @PathVariable UUID productId,
      @AuthenticationPrincipal Jwt jwt) {
    UUID actorId = UUID.fromString(jwt.getSubject());
    return productService.get(workspaceId, actorId, productId);
  }

  @PutMapping("/{productId}")
  public ProductResponse update(
      @PathVariable UUID workspaceId,
      @PathVariable UUID productId,
      @Valid @RequestBody UpdateProductRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    UUID actorId = UUID.fromString(jwt.getSubject());
    return productService.update(workspaceId, actorId, productId, request);
  }

  @DeleteMapping("/{productId}")
  public ResponseEntity<Void> delete(
      @PathVariable UUID workspaceId,
      @PathVariable UUID productId,
      @AuthenticationPrincipal Jwt jwt) {
    UUID actorId = UUID.fromString(jwt.getSubject());
    productService.delete(workspaceId, actorId, productId);
    return ResponseEntity.noContent().build();
  }
}
