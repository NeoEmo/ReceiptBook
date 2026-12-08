package hexletStd.myPet.recipebook.model.enums;

import lombok.Getter;

@Getter
public enum Unit {
	GRAM("г"),
	MILLILITER("мл"),
	PIECE("шт"),
	TEASPOON("ч. л."),
	TABLESPOON("ст. л."),;
	private final String russianName;

	Unit(String russianName) {
		this.russianName = russianName;
	}
}
