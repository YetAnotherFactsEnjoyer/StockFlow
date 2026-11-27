package com.stockflow.supplier.application;

import java.util.List;
import java.util.UUID;

import com.stockflow.product.application.ProductAccessService;
import com.stockflow.supplier.api.dto.SupplierRequest;
import com.stockflow.supplier.domain.Supplier;
import com.stockflow.supplier.domain.exception.SupplierNotFoundException;
import com.stockflow.supplier.persistence.SupplierRepository;
import com.stockflow.workspace.domain.Workspace;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierService {

	private final SupplierRepository supplierRepository;
	private final ProductAccessService accessService;

	public SupplierService(SupplierRepository supplierRepository, ProductAccessService accessService) {
		this.supplierRepository = supplierRepository;
		this.accessService = accessService;
	}

	@Transactional(readOnly = true)
	public List<Supplier> list(UUID workspaceId, UUID actorId) {
		accessService.requireReadableWorkspace(workspaceId, actorId);

		return supplierRepository.findAllByWorkspace_IdAndActiveTrueOrderByNameAsc(workspaceId);
	}

	@Transactional
	public Supplier create(UUID workspaceId, UUID actorId, SupplierRequest request) {
		Workspace workspace = accessService.requireWritableWorkspace(workspaceId, actorId);

		return supplierRepository.save(new Supplier(workspace, normalize(request.name()),
			optional(request.contactName()), optional(request.email()), optional(request.phone()),
			request.active()));
	}

	@Transactional
	public Supplier update(UUID workspaceId, UUID actorId, UUID supplierId, SupplierRequest request) {
		accessService.requireWritableWorkspace(workspaceId, actorId);

		Supplier supplier = supplierRepository.findByIdAndWorkspace_Id(supplierId, workspaceId)
			.orElseThrow(SupplierNotFoundException::new);

		supplier.update(normalize(request.name()), optional(request.contactName()),
			optional(request.email()), optional(request.phone()), request.active());
		return supplier;
	}

	private String normalize(String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("Supplier name must not be blank");
		}

		return value.strip();
	}

	private String optional(String value) {
		return value == null || value.isBlank() ? null : value.strip();
	}
}
