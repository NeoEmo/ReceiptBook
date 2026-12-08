package hexletStd.myPet.recipebook.model.enums;

import lombok.Getter;

@Getter
public enum Cuisine {
	ITALIAN("Итальянская"),
	RUSSIAN("Русская"),
	ASIAN("Азиатская"),
	EUROPEAN("Европейская"),
	AMERICAN("Американская"),;
	private final String russianName;

	Cuisine(String russianName) {
		this.russianName = russianName;
	}
}
