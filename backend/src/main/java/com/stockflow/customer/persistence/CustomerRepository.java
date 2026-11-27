package com.stockflow.customer.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.stockflow.customer.domain.Customer;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

	List<Customer> findAllByWorkspace_IdAndActiveTrueOrderByNameAsc(UUID workspaceId);

	Optional<Customer> findByIdAndWorkspace_Id(UUID id, UUID workspaceId);
}
