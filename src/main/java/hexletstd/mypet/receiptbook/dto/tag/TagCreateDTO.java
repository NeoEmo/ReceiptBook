package hexletstd.mypet.receiptbook.dto.tag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TagCreateDTO {
	@NotBlank @Size(min = 1, max = 50) private String title;
}
