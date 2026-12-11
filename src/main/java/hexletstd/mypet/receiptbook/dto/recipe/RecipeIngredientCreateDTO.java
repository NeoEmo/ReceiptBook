package hexletstd.mypet.receiptbook.dto.recipe;

import hexletstd.mypet.receiptbook.model.enums.Unit;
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
