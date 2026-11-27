package com.stockflow.customer.api;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import com.stockflow.customer.api.dto.CustomerRequest;
import com.stockflow.customer.api.dto.CustomerResponse;
import com.stockflow.customer.application.CustomerService;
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
@RequestMapping("/api/v1/workspaces/{workspaceId}/customers")
public class CustomerController {

	private final CustomerService customerService;

	public CustomerController(CustomerService customerService) {
		this.customerService = customerService;
	}

	@GetMapping
	public List<CustomerResponse> list(@PathVariable UUID workspaceId, @AuthenticationPrincipal Jwt jwt) {
		return customerService.list(workspaceId, actorId(jwt)).stream()
			.map(CustomerResponse::from)
			.toList();
	}

	@PostMapping
	public ResponseEntity<CustomerResponse> create(@PathVariable UUID workspaceId, @Valid @RequestBody CustomerRequest request, @AuthenticationPrincipal Jwt jwt) {
		CustomerResponse response = CustomerResponse.from(
			customerService.create(workspaceId, actorId(jwt), request));

		return ResponseEntity.created(URI.create("/api/v1/workspaces/" + workspaceId
			+ "/customers/" + response.id())).body(response);
	}

	@PutMapping("/{customerId}")
	public CustomerResponse update(@PathVariable UUID workspaceId, @PathVariable UUID customerId, @Valid @RequestBody CustomerRequest request, @AuthenticationPrincipal Jwt jwt) {
		return CustomerResponse.from(
			customerService.update(workspaceId, actorId(jwt), customerId, request));
	}

	private UUID actorId(Jwt jwt) {
		return UUID.fromString(jwt.getSubject());
	}
}
