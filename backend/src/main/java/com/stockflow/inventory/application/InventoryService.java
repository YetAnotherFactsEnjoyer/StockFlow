package com.stockflow.inventory.application;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.UUID;

import com.stockflow.identity.domain.User;
import com.stockflow.identity.persistence.UserRepository;
import com.stockflow.inventory.api.dto.StockMovementRequest;
import com.stockflow.inventory.domain.MovementType;
import com.stockflow.inventory.domain.StockBalance;
import com.stockflow.inventory.domain.StockMovement;
import com.stockflow.inventory.domain.exception.InactiveProductException;
import com.stockflow.inventory.persistence.StockBalanceRepository;
import com.stockflow.inventory.persistence.StockMovementRepository;
import com.stockflow.product.application.ProductAccessService;
import com.stockflow.product.domain.Product;
import com.stockflow.product.domain.exception.ProductNotFoundException;
import com.stockflow.product.persistence.ProductRepository;
import com.stockflow.workspace.domain.Workspace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

	private final ProductAccessService accessService;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;
	private final StockBalanceRepository balanceRepository;
	private final StockMovementRepository movementRepository;

	public InventoryService(ProductAccessService accessService, ProductRepository productRepository, UserRepository userRepository, StockBalanceRepository balanceRepository, StockMovementRepository movementRepository) {
		this.accessService = accessService;
		this.productRepository = productRepository;
		this.userRepository = userRepository;
		this.balanceRepository = balanceRepository;
		this.movementRepository = movementRepository;
	}

	@Transactional(readOnly = true)
	public StockSnapshot getBalance(UUID workspaceId, UUID actorId, UUID productId) {
		accessService.requireReadableWorkspace(workspaceId, actorId);

		Product product = findProduct(workspaceId, productId);

		return balanceRepository.findById(productId)
			.map(balance -> StockSnapshot.from(product, balance.getQuantity(), balance.getUpdatedAt()))
			.orElseGet(() -> StockSnapshot.from(product, BigDecimal.ZERO, null));
	}

	@Transactional(readOnly = true)
	public BigDecimal quantityForProduct(UUID productId) {
		return balanceRepository.findById(productId)
			.map(StockBalance::getQuantity)
			.orElse(BigDecimal.ZERO);
	}

	@Transactional
	public StockMovement addMovement(UUID workspaceId, UUID actorId, UUID productId, StockMovementRequest request) {
		Workspace workspace = accessService.requireWritableWorkspace(workspaceId, actorId);

		Product product = productRepository.findByIdAndWorkspace_IdForUpdate(productId, workspaceId)
			.orElseThrow(ProductNotFoundException::new);

		if (!product.isActive()) {
			throw new InactiveProductException();
		}

		MovementType type = parseType(request.type());
		BigDecimal quantity = normalizeQuantity(request.quantity());

		BigDecimal delta = switch (type) {
			case RECEIPT -> requirePositive(quantity);
			case ISSUE -> requirePositive(quantity).negate();
			case ADJUSTMENT -> requireNonZero(quantity);
		};

		StockBalance balance = balanceRepository.findByProductIdForUpdate(productId)
			.orElseGet(() -> new StockBalance(product));

		balance.apply(delta);
		balanceRepository.saveAndFlush(balance);

		User actor = userRepository.getReferenceById(actorId);

		StockMovement movement = new StockMovement(workspace, product, actor, type, delta,
			optionalText(request.reference()), optionalText(request.note()));

		return movementRepository.saveAndFlush(movement);
	}

	@Transactional(readOnly = true)
	public Page<StockMovement> listMovements(UUID workspaceId, UUID actorId, UUID productId, int page, int size) {
		accessService.requireReadableWorkspace(workspaceId, actorId);

		findProduct(workspaceId, productId);

		if (page < 0 || size < 1 || size > 100) {
			throw new IllegalArgumentException("page must be >= 0 and size between 1 and 100");
		}

		return movementRepository.findAllByWorkspace_IdAndProduct_Id(workspaceId, productId,
			PageRequest.of(page, size, Sort.by("createdAt").descending()
			.and(Sort.by("id").descending())));
	}

	private Product findProduct(UUID workspaceId, UUID productId) {
		return productRepository.findByIdAndWorkspace_Id(productId, workspaceId)
			.orElseThrow(ProductNotFoundException::new);
	}

	private MovementType parseType(String raw) {
		try {
			return MovementType.valueOf(raw.strip().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException | NullPointerException exception) {
			throw new IllegalArgumentException("Invalid movement type");
		}
	}

	private BigDecimal normalizeQuantity(BigDecimal quantity) {
		try {
			return quantity.setScale(4, RoundingMode.UNNECESSARY);
		} catch (ArithmeticException exception) {
			throw new IllegalArgumentException("Quantity supports at most 4 decimal places");
		}
	}

	private BigDecimal requirePositive(BigDecimal quantity) {
		if (quantity.signum() <= 0) {
			throw new IllegalArgumentException("Receipt and issue quantities must be positive");
		}

		return quantity;
	}

	private BigDecimal requireNonZero(BigDecimal quantity) {
		if (quantity.signum() == 0) {
			throw new IllegalArgumentException("Adjustment quantity must not be zero");
		}

		return quantity;
	}

	private String optionalText(String value) {
		return value == null || value.isBlank() ? null : value.strip();
	}
}
