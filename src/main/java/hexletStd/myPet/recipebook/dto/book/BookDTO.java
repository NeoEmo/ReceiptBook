package hexletStd.myPet.recipebook.dto.book;

import com.fasterxml.jackson.annotation.JsonFormat;
import hexletStd.myPet.recipebook.dto.tag.TagDTO;
import hexletStd.myPet.recipebook.model.enums.BookVisibility;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookDTO {
	private Long id;
	private String title;
	private String description;
	private BookVisibility visibility;
	private Long authorId;
	private String authorName;
	private List<TagDTO> tags;
	private long recipeCount;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createdAt;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updatedAt;
	private Long version;
}
