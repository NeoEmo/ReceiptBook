package hexletStd.myPet.recipebook.model;

import lombok.Getter;

@Getter
public enum Difficult {
    EASY("Легко"),
    MEDIUM("Средне"),
    HARD("Сложно");

    private final String russianName;

    Difficult(String russianName) {
        this.russianName = russianName;
    }

}

