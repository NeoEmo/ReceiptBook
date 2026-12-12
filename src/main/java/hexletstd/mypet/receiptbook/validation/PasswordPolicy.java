package hexletstd.mypet.receiptbook.validation;

import hexletstd.mypet.receiptbook.exceptions.BadRequestException;
import java.nio.charset.StandardCharsets;

/**
 * Политика паролей ReceiptBook.
 * <p>
 * Минимум 8 символов; максимум 72 байта в UTF-8, чтобы пароль укладывался
 * в ограничение BCrypt.
 */
public final class PasswordPolicy {
	/**
	 * Минимальная длина пароля в символах.
	 */
	public static final int MIN_LENGTH = 8;
	/**
	 * Максимальная длина пароля в байтах UTF-8.
	 */
	public static final int MAX_BYTES = 72;

	private PasswordPolicy() {
	}

	/**
	 * Проверяет пароль по политике.
	 *
	 * @param password пароль
	 * @return {@code true}, если пароль допустим
	 */
	public static boolean isValid(String password) {
		return password != null
				&& password.length() >= MIN_LENGTH
				&& password.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES;
	}

	/**
	 * Проверяет пароль и выбрасывает понятную ошибку при нарушении политики.
	 *
	 * @param password пароль
	 * @throws BadRequestException если пароль слишком короткий или длинный
	 */
	public static void validate(String password) {
		if (password == null || password.length() < MIN_LENGTH) {
			throw new BadRequestException("Password must contain at least " + MIN_LENGTH + " characters");
		}
		if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
			throw new BadRequestException("Password must not exceed " + MAX_BYTES + " bytes");
		}
	}
}
