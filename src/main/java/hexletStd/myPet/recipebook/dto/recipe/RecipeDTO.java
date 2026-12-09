package hexletStd.myPet.recipebook.dto.recipe;

import com.fasterxml.jackson.annotation.JsonFormat;
import hexletStd.myPet.recipebook.dto.category.CategoryDTO;
import hexletStd.myPet.recipebook.dto.tag.TagDTO;
import hexletStd.myPet.recipebook.model.enums.Cuisine;
import hexletStd.myPet.recipebook.model.enums.Difficulty;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecipeDTO {
	private Long id;
	private String title;
	private String description;
	private CategoryDTO category;
	private Difficulty difficulty;
	private Cuisine cuisine;
	private int portions;
	private int calories;
	private int time;
	private String sources;
	private Long bookId;
	private String bookTitle;
	private Long authorId;
	private String authorName;
	private List<TagDTO> tags;
	private List<StepDTO> steps;
	private List<RecipeIngredientDTO> ingredients;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createdAt;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updatedAt;
	private Long version;
}
