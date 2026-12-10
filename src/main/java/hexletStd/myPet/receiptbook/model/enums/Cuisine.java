package hexletstd.mypet.receiptbook.model.enums;

import lombok.Getter;

/**
 * Кухня рецепта.
 * <p>
 * Используется в {@code RecipeDTO}, {@code RecipeCreateDTO},
 * {@code RecipePatchDTO} и {@code RecipeParamsDTO}.
 */
@Getter
public enum Cuisine {
	/**
	 * Итальянская кухня.
	 */
	ITALIAN("Итальянская"),
	/**
	 * Русская кухня.
	 */
	RUSSIAN("Русская"),
	/**
	 * Азиатская кухня.
	 */
	ASIAN("Азиатская"),
	/**
	 * Европейская кухня.
	 */
	EUROPEAN("Европейская"),
	/**
	 * Американская кухня.
	 */
	AMERICAN("Американская"),
	/**
	 * Вариант, когда кухня не указана
	 */
	UNKNOWN("Не указана"),;
	/**
	 * Человекочитаемое название кухни.
	 */
	private final String russianName;

	Cuisine(String russianName) {
		this.russianName = russianName;
	}
}
