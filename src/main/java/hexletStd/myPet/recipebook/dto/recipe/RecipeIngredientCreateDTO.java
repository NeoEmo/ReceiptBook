package hexletStd.myPet.recipebook.dto.recipe;

import hexletStd.myPet.recipebook.model.enums.Unit;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecipeIngredientCreateDTO {
	@NotNull private Long ingredientId;
	@NotNull @Positive private Double amount;
	@NotNull private Unit unit;
}
