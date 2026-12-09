package hexletStd.myPet.recipebook.dto.recipe;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StepCreateDTO {
	@NotBlank private String description;
}
