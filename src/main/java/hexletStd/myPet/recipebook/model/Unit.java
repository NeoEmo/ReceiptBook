package hexletStd.myPet.recipebook.model;

import lombok.Getter;

@Getter
public enum Unit {
    GRAM("г"),
    MILLILITER("мл"),
    PIECE("шт"),
    TEASPOON("ч. л."),
    TABLESPOON("ст. л.");

    private final String russianName;

    Unit(String displayName) {
        this.russianName = displayName;
    }
}
