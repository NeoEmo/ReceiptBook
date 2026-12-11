package hexletstd.mypet.receiptbook.dto.ingredient;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IngredientCreateDTO {
	@NotBlank @Size(max = 100) private String name;
}
