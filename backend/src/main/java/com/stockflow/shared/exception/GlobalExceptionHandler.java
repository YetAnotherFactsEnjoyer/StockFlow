package com.stockflow.shared.exception;

import com.stockflow.identity.domain.exception.EmailAlreadyUsedException;
import com.stockflow.identity.domain.exception.InvalidCredentialsException;
import com.stockflow.identity.domain.exception.InvalidPasswordException;
import com.stockflow.identity.domain.exception.UserNotFoundException;
import com.stockflow.product.domain.exception.ProductNotFoundException;
import com.stockflow.product.domain.exception.ProductSkuConflictException;
import com.stockflow.inventory.domain.exception.InactiveProductException;
import com.stockflow.inventory.domain.exception.InsufficientStockException;
import com.stockflow.supplier.domain.exception.SupplierNotFoundException;
import com.stockflow.customer.domain.exception.CustomerNotFoundException;
import com.stockflow.membership.domain.exception.MembershipAlreadyExistsException;
import com.stockflow.workspace.domain.exception.WorkspaceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(EmailAlreadyUsedException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ApiError emailConflict(EmailAlreadyUsedException ignored) {
		return error("EMAIL_ALREADY_USED", "Email already in use");
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	public ApiError invalidCredentials(InvalidCredentialsException ignored) {
		return error("INVALID_CREDENTIALS", "Invalid email or password");
	}

	@ExceptionHandler(InvalidPasswordException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiError invalidPassword(InvalidPasswordException exception) {
		return error("INVALID_PASSWORD", exception.getMessage());
	}

	@ExceptionHandler(UserNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ApiError userNotFound(UserNotFoundException ignored) {
		return error("USER_NOT_FOUND", "User not found");
	}

	@ExceptionHandler(WorkspaceNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ApiError workspaceNotFound(WorkspaceNotFoundException ignored) {
		return error("WORKSPACE_NOT_FOUND", "Workspace not found");
	}

	@ExceptionHandler(MembershipAlreadyExistsException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ApiError membershipConflict(MembershipAlreadyExistsException ignored) {
		return error("MEMBERSHIP_ALREADY_EXISTS", "User is already a workspace member");
	}

	@ExceptionHandler(IllegalArgumentException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiError invalidArgument(IllegalArgumentException exception) {
		return error("INVALID_ARGUMENT", exception.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiError invalidBody(MethodArgumentNotValidException exception) {
		var fields = exception.getBindingResult().getFieldErrors();
		String message = fields.isEmpty()
				? "Invalid request"
				: fields.getFirst().getField() + ": " + fields.getFirst().getDefaultMessage();
		return error("VALIDATION_FAILED", message);
	}

	@ExceptionHandler({ HttpMessageNotReadableException.class,
			MethodArgumentTypeMismatchException.class,
			MissingServletRequestParameterException.class,
			ConstraintViolationException.class,
			HandlerMethodValidationException.class })
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiError malformedRequest(Exception ignored) {
		return error("INVALID_REQUEST", "Invalid request");
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ApiError dataConflict(DataIntegrityViolationException ignored) {
		return error("DATA_CONFLICT", "Request conflicts with existing data");
	}

	@ExceptionHandler(AuthenticationException.class)
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	public ApiError unauthenticated(AuthenticationException ignored) {
		return error("UNAUTHORIZED", "Authentication required");
	}

	@ExceptionHandler(AccessDeniedException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public ApiError forbidden(AccessDeniedException ignored) {
		return error("FORBIDDEN", "Access denied");
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiError> unexpected(Exception exception) {
		if (exception instanceof ErrorResponse frameworkError) {
			return ResponseEntity.status(frameworkError.getStatusCode())
					.body(error("REQUEST_FAILED", "Request could not be processed"));
		}
		return ResponseEntity.internalServerError()
				.body(error("INTERNAL_ERROR", "An unexpected error occurred"));
	}

	@ExceptionHandler(ProductNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ApiError productNotFound(ProductNotFoundException ignored) {
		return error("PRODUCT_NOT_FOUND", "Product not found");
	}

	@ExceptionHandler(ProductSkuConflictException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ApiError productSkuConflict(ProductSkuConflictException ignored) {
		return error("PRODUCT_SKU_CONFLICT", "SKU already used in this workspace");
	}

	@ExceptionHandler(InsufficientStockException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ApiError insufficientStock(InsufficientStockException ignored) {
		return error("INSUFFICIENT_STOCK", "Movement would make stock negative");
	}

	@ExceptionHandler(InactiveProductException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ApiError inactiveProduct(InactiveProductException ignored) {
		return error("INACTIVE_PRODUCT", "Inactive products cannot receive stock movements");
	}

	@ExceptionHandler(SupplierNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ApiError supplierNotFound(SupplierNotFoundException ignored) {
		return error("SUPPLIER_NOT_FOUND", "Supplier not found");
	}

	@ExceptionHandler(CustomerNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ApiError customerNotFound(CustomerNotFoundException ignored) {
		return error("CUSTOMER_NOT_FOUND", "Customer not found");
	}

	private ApiError error(String code, String message) {
		return new ApiError(code, message, Instant.now());
	}
}
