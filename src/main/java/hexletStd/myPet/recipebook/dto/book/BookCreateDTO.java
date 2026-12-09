package hexletStd.myPet.recipebook.dto.book;

import hexletStd.myPet.recipebook.model.enums.BookVisibility;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookCreateDTO {
	@NotBlank private String title;
	private String description;
	private BookVisibility visibility;
	private Set<Long> tagIds;
}
