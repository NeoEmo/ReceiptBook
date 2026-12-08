package hexletStd.myPet.recipebook.model.enums;

import lombok.Getter;

@Getter
public enum Difficulty {
	EASY("Легко"),
	MEDIUM("Средне"),
	HARD("Сложно"),;
	private final String russianName;

	Difficulty(String russianName) {
		this.russianName = russianName;
	}
}
