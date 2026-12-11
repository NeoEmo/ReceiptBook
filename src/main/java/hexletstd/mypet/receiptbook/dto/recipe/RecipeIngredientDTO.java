package hexletstd.mypet.receiptbook.dto.recipe;

import hexletstd.mypet.receiptbook.model.enums.Unit;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecipeIngredientDTO {
	private Long id;
	private Long ingredientId;
	private String ingredientName;
	private double amount;
	private Unit unit;
	private String unitLabel;
}
