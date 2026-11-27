package com.stockflow.inventory.api;

import java.net.URI;
import java.util.UUID;

import com.stockflow.inventory.api.dto.StockBalanceResponse;
import com.stockflow.inventory.api.dto.StockMovementRequest;
import com.stockflow.inventory.api.dto.StockMovementResponse;
import com.stockflow.inventory.application.InventoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/products/{productId}/inventory")
public class InventoryController {

	private final InventoryService inventoryService;

	public InventoryController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@GetMapping("/balance")
	public StockBalanceResponse getBalance(@PathVariable UUID workspaceId, @PathVariable UUID productId, @AuthenticationPrincipal Jwt jwt) {
		return StockBalanceResponse.from(inventoryService.getBalance(
			workspaceId, UUID.fromString(jwt.getSubject()), productId));
	}

	@PostMapping("/movements")
	public ResponseEntity<StockMovementResponse> addMovement(@PathVariable UUID workspaceId, @PathVariable UUID productId, @Valid @RequestBody StockMovementRequest request, @AuthenticationPrincipal Jwt jwt) {
		StockMovementResponse response = StockMovementResponse.from(inventoryService.addMovement(
			workspaceId, UUID.fromString(jwt.getSubject()), productId, request));

		return ResponseEntity.created(URI.create("/api/v1/workspaces/" + workspaceId
			+ "/products/" + productId + "/inventory/movements/" + response.id())).body(response);
	}

	@GetMapping("/movements")
	public Page<StockMovementResponse> listMovements(@PathVariable UUID workspaceId, @PathVariable UUID productId, @AuthenticationPrincipal Jwt jwt, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
		return inventoryService.listMovements(workspaceId, UUID.fromString(jwt.getSubject()),
			productId, page, size).map(StockMovementResponse::from);
	}
}
