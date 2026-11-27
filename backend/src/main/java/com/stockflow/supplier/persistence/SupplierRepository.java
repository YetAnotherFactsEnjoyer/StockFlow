package com.stockflow.supplier.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.stockflow.supplier.domain.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, UUID> {

	List<Supplier> findAllByWorkspace_IdAndActiveTrueOrderByNameAsc(UUID workspaceId);

	Optional<Supplier> findByIdAndWorkspace_Id(UUID id, UUID workspaceId);
}
