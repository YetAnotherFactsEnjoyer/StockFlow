package com.stockflow.supplier.api;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import com.stockflow.supplier.api.dto.SupplierRequest;
import com.stockflow.supplier.api.dto.SupplierResponse;
import com.stockflow.supplier.application.SupplierService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/suppliers")
public class SupplierController {

	private final SupplierService supplierService;

	public SupplierController(SupplierService supplierService) {
		this.supplierService = supplierService;
	}

	@GetMapping
	public List<SupplierResponse> list(@PathVariable UUID workspaceId, @AuthenticationPrincipal Jwt jwt) {
		return supplierService.list(workspaceId, actorId(jwt)).stream()
			.map(SupplierResponse::from)
			.toList();
	}

	@PostMapping
	public ResponseEntity<SupplierResponse> create(@PathVariable UUID workspaceId, @Valid @RequestBody SupplierRequest request, @AuthenticationPrincipal Jwt jwt) {
		SupplierResponse response = SupplierResponse.from(
			supplierService.create(workspaceId, actorId(jwt), request));

		return ResponseEntity.created(URI.create("/api/v1/workspaces/" + workspaceId
			+ "/suppliers/" + response.id())).body(response);
	}

	@PutMapping("/{supplierId}")
	public SupplierResponse update(@PathVariable UUID workspaceId, @PathVariable UUID supplierId, @Valid @RequestBody SupplierRequest request, @AuthenticationPrincipal Jwt jwt) {
		return SupplierResponse.from(
			supplierService.update(workspaceId, actorId(jwt), supplierId, request));
	}

	private UUID actorId(Jwt jwt) {
		return UUID.fromString(jwt.getSubject());
	}
}
