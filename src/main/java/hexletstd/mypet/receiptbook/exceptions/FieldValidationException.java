package hexletstd.mypet.receiptbook.exceptions;

import java.util.Map;

/**
 * Ошибка валидации с привязкой сообщений к конкретным полям запроса.
 * <p>
 * Используется сервисами там, где стандартной Bean Validation недостаточно,
 * например для вложенных элементов списков.
 */
public class FieldValidationException extends BadRequestException {
	private final Map<String, String> fieldErrors;

	public FieldValidationException(Map<String, String> fieldErrors) {
		super("Invalid request data");
		this.fieldErrors = Map.copyOf(fieldErrors);
	}

	public Map<String, String> getFieldErrors() {
		return fieldErrors;
	}
}
