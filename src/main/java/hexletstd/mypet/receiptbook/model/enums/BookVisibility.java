package hexletstd.mypet.receiptbook.model.enums;

import lombok.Getter;

/**
 * Видимость книги.
 * <p>
 * Используется в {@code BookDTO}, {@code BookCreateDTO} и {@code BookPatchDTO}.
 */
@Getter
public enum BookVisibility {
	/**
	 * Книга видна только автору и администратору.
	 */
	PRIVATE("Приватная"),
	/**
	 * Книга доступна всем для чтения.
	 */
	PUBLIC("Публичная"),;
	/**
	 * Человекочитаемое название видимости.
	 */
	private final String russianName;

	BookVisibility(String russianName) {
		this.russianName = russianName;
	}
}
