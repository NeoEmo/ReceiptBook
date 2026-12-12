package hexletstd.mypet.receiptbook.exceptions;

/**
 * Исключение для временно недоступной внешней интеграции.
 * <p>
 * Например, Google-вход не настроен на этом окружении.
 */
public class ServiceUnavailableException extends RuntimeException {
	public ServiceUnavailableException(String message) {
		super(message);
	}
}
