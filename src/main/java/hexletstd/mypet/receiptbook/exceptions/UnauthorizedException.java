package hexletstd.mypet.receiptbook.exceptions;

/**
 * Исключение для запросов, которым требуется аутентификация.
 * <p>
 * В отличие от {@link ForbiddenException}, означает не «нет прав»,
 * а «пользователь не аутентифицирован». Мапится в HTTP 401.
 */
public class UnauthorizedException extends RuntimeException {
	public UnauthorizedException(String message) {
		super(message);
	}
}
