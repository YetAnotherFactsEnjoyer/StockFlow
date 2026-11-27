package com.stockflow.inventory.persistence;

import java.util.UUID;

import com.stockflow.inventory.domain.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {

	Page<StockMovement> findAllByWorkspace_IdAndProduct_Id(
			UUID workspaceId, UUID productId, Pageable pageable);
}
