package com.stockflow.product.application;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.stockflow.customer.domain.Customer;
import com.stockflow.customer.domain.exception.CustomerNotFoundException;
import com.stockflow.customer.persistence.CustomerRepository;
import com.stockflow.inventory.api.dto.StockMovementRequest;
import com.stockflow.inventory.application.InventoryService;
import com.stockflow.inventory.domain.MovementType;
import com.stockflow.inventory.domain.StockMovement;
import com.stockflow.product.api.dto.ProductCommercialRequest;
import com.stockflow.product.api.dto.ProductCustomerRequest;
import com.stockflow.product.api.dto.ProductDetailsRequest;
import com.stockflow.product.api.dto.ProductInventoryRequest;
import com.stockflow.product.api.dto.ProductRequest;
import com.stockflow.product.api.dto.ProductResponse;
import com.stockflow.product.api.dto.ProductSupplierRequest;
import com.stockflow.product.api.dto.UpdateProductRequest;
import com.stockflow.product.domain.Product;
import com.stockflow.product.domain.ProductAvailability;
import com.stockflow.product.domain.ProductCustomer;
import com.stockflow.product.domain.ProductSupplier;
import com.stockflow.product.domain.ProductType;
import com.stockflow.product.domain.StockUnit;
import com.stockflow.product.domain.exception.ProductNotFoundException;
import com.stockflow.product.domain.exception.ProductSkuConflictException;
import com.stockflow.product.persistence.ProductRepository;
import com.stockflow.supplier.domain.Supplier;
import com.stockflow.supplier.domain.exception.SupplierNotFoundException;
import com.stockflow.supplier.persistence.SupplierRepository;
import com.stockflow.workspace.domain.Workspace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

	private final ProductRepository productRepository;
	private final ProductAccessService accessService;
	private final SupplierRepository supplierRepository;
	private final CustomerRepository customerRepository;
	private final InventoryService inventoryService;

	public ProductService(ProductRepository productRepository, ProductAccessService accessService,
		SupplierRepository supplierRepository, CustomerRepository customerRepository,
		InventoryService inventoryService) {
		this.productRepository = productRepository;
		this.accessService = accessService;
		this.supplierRepository = supplierRepository;
		this.customerRepository = customerRepository;
		this.inventoryService = inventoryService;
	}

	@Transactional
	public ProductResponse create(UUID workspaceId, UUID actorId, ProductRequest request) {
		Workspace workspace = accessService.requireWritableWorkspace(workspaceId, actorId);
		ProductDetailsRequest details = request.details();

		String name = requireName(details.name());
		String sku = optionalText(details.sku());
		ensureSkuAvailable(workspaceId, sku, null);
		ProductType type = parseEnum(ProductType.class, details.type(), "type");
		StockUnit unit = parseEnum(StockUnit.class, details.stockUnit(), "stockUnit");
		String customUnit = normalizeCustomUnit(unit, details.customStockUnit());

		Product product = new Product(workspace, name, sku, optionalText(details.description()),
			type, unit, customUnit);
		applyInventoryDetails(product, request.inventory());
		applyCommercialDetails(product, request.commercial(), type);
		product.replaceSupplierLinks(createSupplierLinks(workspaceId, request.suppliers()));
		product.replaceCustomerLinks(createCustomerLinks(workspaceId, request.commercial()));
		productRepository.save(product);

		BigDecimal initialQuantity = initialQuantity(request.inventory());
		if (initialQuantity.signum() > 0) {
			inventoryService.addMovement(workspaceId, actorId, product.getId(),
				new StockMovementRequest(MovementType.RECEIPT.name(), initialQuantity, null,
					"Initial stock"));
		}

		return toResponse(product);
	}

	@Transactional(readOnly = true)
	public Page<ProductResponse> list(UUID workspaceId, UUID actorId, int page, int size) {
		accessService.requireReadableWorkspace(workspaceId, actorId);
		if (page < 0 || size < 1 || size > 100) {
			throw new IllegalArgumentException("page must be >= 0 and size between 1 and 100");
		}

		return productRepository.findAllByWorkspace_Id(workspaceId,
			PageRequest.of(page, size, Sort.by("createdAt").descending()
				.and(Sort.by("id").descending())))
			.map(this::toResponse);
	}

	@Transactional(readOnly = true)
	public ProductResponse get(UUID workspaceId, UUID actorId, UUID productId) {
		accessService.requireReadableWorkspace(workspaceId, actorId);

		return toResponse(findProduct(workspaceId, productId));
	}

	@Transactional
	public ProductResponse update(UUID workspaceId, UUID actorId, UUID productId,
		UpdateProductRequest request) {
		accessService.requireWritableWorkspace(workspaceId, actorId);
		Product product = findProduct(workspaceId, productId);
		ProductDetailsRequest details = request.details();

		String name = requireName(details.name());
		String sku = optionalText(details.sku());
		ensureSkuAvailable(workspaceId, sku, productId);
		ProductType type = parseEnum(ProductType.class, details.type(), "type");
		StockUnit unit = parseEnum(StockUnit.class, details.stockUnit(), "stockUnit");
		String customUnit = normalizeCustomUnit(unit, details.customStockUnit());

		product.changeDetails(name, sku, optionalText(details.description()), type, unit, customUnit);
		if (request.inventory() != null) {
			applyInventoryDetails(product, request.inventory());
		}
		if (request.commercial() != null) {
			applyCommercialDetails(product, request.commercial(), type);
		}
		if (request.suppliers() != null) {
			product.replaceSupplierLinks(createSupplierLinks(workspaceId, request.suppliers()));
		}
		if (request.commercial() != null && request.commercial().customers() != null) {
			product.replaceCustomerLinks(createCustomerLinks(workspaceId, request.commercial()));
		}

		BigDecimal requestedQuantity = request.inventory() == null
			? null
			: request.inventory().initialQuantity();
		if (requestedQuantity != null) {
			BigDecimal currentQuantity = inventoryService.quantityForProduct(productId);
			BigDecimal delta = requestedQuantity.subtract(currentQuantity);
			if (delta.signum() != 0) {
				if (!product.isActive() && request.active()) {
					product.setActive(true);
				}
				inventoryService.addMovement(workspaceId, actorId, productId,
					new StockMovementRequest(MovementType.ADJUSTMENT.name(), delta, null,
						"Stock adjusted while editing product"));
			}
		}

		product.setActive(request.active());
		return toResponse(product);
	}

	@Transactional
	public void delete(UUID workspaceId, UUID actorId, UUID productId) {
		accessService.requireWritableWorkspace(workspaceId, actorId);
		Product product = findProduct(workspaceId, productId);
		product.setActive(false);
	}

	private ProductResponse toResponse(Product product) {
		return ProductResponse.from(product, inventoryService.quantityForProduct(product.getId()));
	}

	private List<ProductSupplier> createSupplierLinks(UUID workspaceId,
		List<ProductSupplierRequest> requests) {
		if (requests == null || requests.isEmpty()) {
			return List.of();
		}

		long preferredCount = requests.stream().filter(ProductSupplierRequest::preferred).count();
		if (preferredCount != 1) {
			throw new IllegalArgumentException("Choose exactly one preferred supplier.");
		}

		List<ProductSupplier> links = new ArrayList<>();
		for (ProductSupplierRequest request : requests) {
			Supplier supplier = supplierRepository.findByIdAndWorkspace_Id(
				request.supplierId(), workspaceId).orElseThrow(SupplierNotFoundException::new);
			if (!supplier.isActive()) {
				throw new IllegalArgumentException("Inactive suppliers cannot be linked to products");
			}
			links.add(new ProductSupplier(supplier, optionalText(request.supplierSku()),
				request.purchasePrice(), request.minimumOrderQuantity(), request.leadTimeDays(),
				request.preferred()));
		}
		return links;
	}

	private List<ProductCustomer> createCustomerLinks(UUID workspaceId,
		ProductCommercialRequest commercial) {
		if (commercial == null || commercial.customers() == null) {
			return List.of();
		}

		ProductAvailability availability = parseEnum(ProductAvailability.class,
			commercial.availability(), "availability");
		if (availability != ProductAvailability.SELECTED_CUSTOMERS && !commercial.customers().isEmpty()) {
			throw new IllegalArgumentException("Customers can only be linked for selected-customer availability");
		}

		List<ProductCustomer> links = new ArrayList<>();
		for (ProductCustomerRequest request : commercial.customers()) {
			Customer customer = customerRepository.findByIdAndWorkspace_Id(
				request.customerId(), workspaceId).orElseThrow(CustomerNotFoundException::new);
			if (!customer.isActive()) {
				throw new IllegalArgumentException("Inactive customers cannot be linked to products");
			}
			links.add(new ProductCustomer(customer, optionalText(request.customerSku()),
				request.sellingPrice(), request.minimumOrderQuantity()));
		}
		return links;
	}

	private void applyInventoryDetails(Product product, ProductInventoryRequest inventory) {
		if (inventory == null) {
			product.updateInventoryDetails(null, null);
			return;
		}
		product.updateInventoryDetails(inventory.reorderLevel(), optionalText(inventory.barcode()));
	}

	private void applyCommercialDetails(Product product, ProductCommercialRequest commercial,
		ProductType type) {
		ProductAvailability availability = commercial == null
			? defaultAvailability(type)
			: parseEnum(ProductAvailability.class, commercial.availability(), "availability");
		BigDecimal sellingPrice = commercial == null ? null : commercial.defaultSellingPrice();
		if (availability == ProductAvailability.INTERNAL) {
			sellingPrice = null;
		}
		product.updateCommercialDetails(availability, sellingPrice);
	}

	private ProductAvailability defaultAvailability(ProductType type) {
		return type == ProductType.FINISHED_GOOD
			? ProductAvailability.ALL_CUSTOMERS
			: ProductAvailability.INTERNAL;
	}

	private BigDecimal initialQuantity(ProductInventoryRequest inventory) {
		return inventory == null || inventory.initialQuantity() == null
			? BigDecimal.ZERO
			: inventory.initialQuantity();
	}

	private Product findProduct(UUID workspaceId, UUID productId) {
		return productRepository.findByIdAndWorkspace_Id(productId, workspaceId)
			.orElseThrow(ProductNotFoundException::new);
	}

	private void ensureSkuAvailable(UUID workspaceId, String sku, UUID excludedId) {
		if (sku == null) {
			return;
		}

		boolean exists = excludedId == null
			? productRepository.existsByWorkspace_IdAndSkuIgnoreCase(workspaceId, sku)
			: productRepository.existsByWorkspace_IdAndSkuIgnoreCaseAndIdNot(
				workspaceId, sku, excludedId);
		if (exists) {
			throw new ProductSkuConflictException();
		}
	}

	private String requireName(String name) {
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("Product name must not be blank");
		}

		String normalized = name.strip();
		if (normalized.length() > 255) {
			throw new IllegalArgumentException("Product name is too long");
		}
		return normalized;
	}

	private String optionalText(String text) {
		return text == null || text.isBlank() ? null : text.strip();
	}

	private String normalizeCustomUnit(StockUnit unit, String customUnit) {
		String normalized = optionalText(customUnit);
		if (unit == StockUnit.CUSTOM && normalized == null) {
			throw new IllegalArgumentException("customStockUnit is required for custom unit");
		}
		if (unit != StockUnit.CUSTOM && normalized != null) {
			throw new IllegalArgumentException("customStockUnit is only allowed for custom unit");
		}
		return normalized;
	}

	private <T extends Enum<T>> T parseEnum(Class<T> type, String raw, String field) {
		try {
			return Enum.valueOf(type, raw.strip().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException | NullPointerException exception) {
			throw new IllegalArgumentException("Invalid " + field + " value");
		}
	}
}
