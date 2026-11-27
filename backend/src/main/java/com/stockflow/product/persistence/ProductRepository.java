package com.stockflow.product.persistence;

import java.util.Optional;
import java.util.UUID;

import com.stockflow.product.domain.Product;
import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, UUID> {

	Page<Product> findAllByWorkspace_Id(UUID workspaceId, Pageable pageable);

	Optional<Product> findByIdAndWorkspace_Id(UUID id, UUID workspaceId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Product p where p.id = :id and p.workspace.id = :workspaceId")
	Optional<Product> findByIdAndWorkspace_IdForUpdate(@Param("id") UUID id, @Param("workspaceId") UUID workspaceId);

	boolean existsByWorkspace_IdAndSkuIgnoreCase(UUID workspaceId, String sku);

	boolean existsByWorkspace_IdAndSkuIgnoreCaseAndIdNot(
			UUID workspaceId, String sku, UUID id);
}
