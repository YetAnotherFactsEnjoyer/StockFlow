package com.stockflow.inventory.persistence;

import java.util.Optional;
import java.util.UUID;

import com.stockflow.inventory.domain.StockBalance;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockBalanceRepository extends JpaRepository<StockBalance, UUID> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select b from StockBalance b where b.productId = :productId")
	Optional<StockBalance> findByProductIdForUpdate(@Param("productId") UUID productId);
}
