package hexletStd.myPet.recipebook.dto.tag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TagCreateDTO {
	@NotBlank @Size(max = 50) private String title;
}
