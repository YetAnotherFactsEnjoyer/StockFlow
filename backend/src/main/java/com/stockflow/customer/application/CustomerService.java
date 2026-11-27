package com.stockflow.customer.application;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.stockflow.customer.api.dto.CustomerRequest;
import com.stockflow.customer.domain.Customer;
import com.stockflow.customer.domain.CustomerType;
import com.stockflow.customer.domain.exception.CustomerNotFoundException;
import com.stockflow.customer.persistence.CustomerRepository;
import com.stockflow.product.application.ProductAccessService;
import com.stockflow.workspace.domain.Workspace;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

	private final CustomerRepository customerRepository;
	private final ProductAccessService accessService;

	public CustomerService(CustomerRepository customerRepository, ProductAccessService accessService) {
		this.customerRepository = customerRepository;
		this.accessService = accessService;
	}

	@Transactional(readOnly = true)
	public List<Customer> list(UUID workspaceId, UUID actorId) {
		accessService.requireReadableWorkspace(workspaceId, actorId);

		return customerRepository.findAllByWorkspace_IdAndActiveTrueOrderByNameAsc(workspaceId);
	}

	@Transactional
	public Customer create(UUID workspaceId, UUID actorId, CustomerRequest request) {
		Workspace workspace = accessService.requireWritableWorkspace(workspaceId, actorId);

		return customerRepository.save(new Customer(workspace, normalize(request.name()),
			parseType(request.type()), optional(request.contactName()), optional(request.email()),
			optional(request.phone()), request.active()));
	}

	@Transactional
	public Customer update(UUID workspaceId, UUID actorId, UUID customerId, CustomerRequest request) {
		accessService.requireWritableWorkspace(workspaceId, actorId);

		Customer customer = customerRepository.findByIdAndWorkspace_Id(customerId, workspaceId)
			.orElseThrow(CustomerNotFoundException::new);

		customer.update(normalize(request.name()), parseType(request.type()),
			optional(request.contactName()), optional(request.email()), optional(request.phone()),
			request.active());
		return customer;
	}

	private CustomerType parseType(String raw) {
		try {
			return CustomerType.valueOf(raw.strip().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException | NullPointerException exception) {
			throw new IllegalArgumentException("Invalid customer type");
		}
	}

	private String normalize(String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("Customer name must not be blank");
		}

		return value.strip();
	}

	private String optional(String value) {
		return value == null || value.isBlank() ? null : value.strip();
	}
}
