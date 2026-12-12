package hexletstd.mypet.receiptbook.handler;

import hexletstd.mypet.receiptbook.exceptions.BadRequestException;
import hexletstd.mypet.receiptbook.exceptions.ConflictException;
import hexletstd.mypet.receiptbook.exceptions.ForbiddenException;
import hexletstd.mypet.receiptbook.exceptions.ResourceAlreadyExistsException;
import hexletstd.mypet.receiptbook.exceptions.ResourceNotFoundException;
import hexletstd.mypet.receiptbook.exceptions.ServiceUnavailableException;
import hexletstd.mypet.receiptbook.exceptions.UnauthorizedException;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionsHandler {
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleResourceNotFoundException(ResourceNotFoundException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
	}

	@ExceptionHandler(ResourceAlreadyExistsException.class)
	public ResponseEntity<Map<String, String>> handleResourceAlreadyExistsException(
			ResourceAlreadyExistsException e
	) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
	}

	@ExceptionHandler(ForbiddenException.class)
	public ResponseEntity<Map<String, String>> handleForbiddenException(ForbiddenException e) {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
	}

	@ExceptionHandler(UnauthorizedException.class)
	public ResponseEntity<Map<String, String>> handleUnauthorizedException(UnauthorizedException e) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", e.getMessage()));
	}

	@ExceptionHandler(ServiceUnavailableException.class)
	public ResponseEntity<Map<String, String>> handleServiceUnavailableException(
			ServiceUnavailableException e
	) {
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("message", e.getMessage()));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<Map<String, String>> handleBadRequestException(BadRequestException e) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<Map<String, String>> handleConflictException(ConflictException e) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleMethodArgumentNotValidException(
			MethodArgumentNotValidException e
	) {
		var details = e
			.getBindingResult()
		 .getFieldErrors()
		 .stream()
		 .map(error -> error.getField() + ": " + error.getDefaultMessage())
		 .toList();

		log.warn("Validation failed: {}", details);
		return ResponseEntity
			.status(HttpStatus.BAD_REQUEST)
		 .body(Map.of("message", "Invalid request data", "details", details.toString()));
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, String>> handleHttpMessageNotReadableException(
			HttpMessageNotReadableException e
	) {
		return ResponseEntity
			.status(HttpStatus.BAD_REQUEST)
		 .body(Map.of("message", "Malformed request body"));
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<Map<String, String>> handleMethodArgumentTypeMismatchException(
			MethodArgumentTypeMismatchException e
	) {
		return badRequest("Invalid value for parameter '" + e.getName() + "': " + e.getValue());
	}

	@ExceptionHandler(BindException.class)
	public ResponseEntity<Map<String, String>> handleBindException(BindException e) {
		var details = e
			.getBindingResult()
		 .getFieldErrors()
		 .stream()
		 .map(error -> error.getField() + ": " + error.getDefaultMessage())
		 .toList();
		return badRequest("Invalid request parameters", details);
	}

	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<Map<String, String>> handleHandlerMethodValidationException(
			HandlerMethodValidationException e
	) {
		var details = e
			.getParameterValidationResults()
		 .stream()
		 .flatMap(result -> result
		 	.getResolvableErrors()
		  .stream()
		  .map(error -> result.getMethodParameter().getParameterName() + ": " + error.getDefaultMessage()))
		 .toList();
		return badRequest("Invalid request parameters", details);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<Map<String, String>> handleMissingServletRequestParameterException(
			MissingServletRequestParameterException e
	) {
		return badRequest("Missing required request parameter: " + e.getParameterName());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, String>> handleDataIntegrityViolationException(
			DataIntegrityViolationException e
	) {
		log.warn("Data integrity violation", e);
		return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Data integrity violation"));
	}

	@ExceptionHandler(ObjectOptimisticLockingFailureException.class)
	public ResponseEntity<Map<String, String>> handleOptimisticLockingFailureException(
			ObjectOptimisticLockingFailureException e
	) {
		return ResponseEntity
			.status(HttpStatus.CONFLICT)
		 .body(Map.of("message", "Resource was modified by another request, reload and try again"));
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<Map<String, String>> handleAuthenticationException(AuthenticationException e) {
		return ResponseEntity
			.status(HttpStatus.UNAUTHORIZED)
		 .body(Map.of("message", "Invalid email or password"));
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<Map<String, String>> handleAccessDeniedException(AccessDeniedException e) {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Access denied"));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, String>> handleException(Exception e) {
		log.error("Unexpected server error", e);
		return ResponseEntity
			.status(HttpStatus.INTERNAL_SERVER_ERROR)
		 .body(Map.of("message", "Internal server error"));
	}

	private ResponseEntity<Map<String, String>> badRequest(String message) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", message));
	}

	private ResponseEntity<Map<String, String>> badRequest(String message, List<String> details) {
		return ResponseEntity
			.status(HttpStatus.BAD_REQUEST)
		 .body(Map.of("message", message, "details", details.toString()));
	}
}
