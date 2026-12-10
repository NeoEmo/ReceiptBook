package hexletstd.mypet.receiptbook.model.enums;

import lombok.Getter;

/**
 * Роль пользователя в системе.
 * <p>
 * Используется в {@code UserDTO} и в JWT-claims для проверки прав доступа.
 */
@Getter
public enum Role {
	/**
	 * Обычный зарегистрированный пользователь.
	 */
	USER("Пользователь"),
	/**
	 * Администратор с расширенными правами.
	 */
	ADMIN("Администратор"),;
	/**
	 * Человекочитаемое название роли.
	 */
	private final String russianName;

	Role(String russianName) {
		this.russianName = russianName;
	}
}
