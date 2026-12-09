package hexletStd.myPet.recipebook.model.enums;

import lombok.Getter;

/**
 * Сложность приготовления рецепта.
 * <p>
 * Используется в {@code RecipeDTO}, {@code RecipeCreateDTO},
 * {@code RecipePatchDTO} и {@code RecipeParamsDTO}.
 */
@Getter
public enum Difficulty {
	/**
	 * Лёгкий рецепт.
	 */
	EASY("Легко"),
	/**
	 * Средняя сложность.
	 */
	MEDIUM("Средне"),
	/**
	 * Сложный рецепт.
	 */
	HARD("Сложно");

	/**
	 * Человекочитаемое название сложности.
	 */
	private final String russianName;

	Difficulty(String russianName) {
		this.russianName = russianName;
	}
}
