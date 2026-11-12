package com.stockflow.product.persistence;

import java.util.Optional;
import java.util.UUID;

import com.stockflow.product.domain.Product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, UUID> {

  Page<Product> findAllByWorkspace_Id(UUID workspaceId, Pageable pageable);

  Optional<Product> findByIdAndWorkspace_Id(UUID id, UUID workspaceId);

  boolean existsByWorkspace_IdAndSkuIgnoreCase(UUID workspaceId, String sku);

  boolean existsByWorkspace_IdAndSkuIgnoreCaseAndIdNot(
      UUID workspaceId, String sku, UUID id);
}
