package hexletstd.mypet.receiptbook.exceptions;

/**
 * Исключение конфликта состояния, например конфликта версий рецепта.
 */
public class ConflictException extends RuntimeException {
	public ConflictException(String message) {
		super(message);
	}
}
