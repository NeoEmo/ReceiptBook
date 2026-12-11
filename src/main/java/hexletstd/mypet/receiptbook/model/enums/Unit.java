package hexletstd.mypet.receiptbook.model.enums;

import lombok.Getter;

/**
 * Единица измерения количества ингредиента.
 * <p>
 * Используется в {@code RecipeIngredientDTO} и {@code RecipeIngredientCreateDTO}.
 */
@Getter
public enum Unit {
	/**
	 * Граммы.
	 */
	GRAM("г"),
	/**
	 * Миллилитры.
	 */
	MILLILITER("мл"),
	/**
	 * Штуки.
	 */
	PIECE("шт"),
	/**
	 * Чайные ложки.
	 */
	TEASPOON("ч. л."),
	/**
	 * Столовые ложки.
	 */
	TABLESPOON("ст. л."),;
	/**
	 * Человекочитаемое обозначение единицы измерения.
	 */
	private final String russianName;

	Unit(String russianName) {
		this.russianName = russianName;
	}
}
