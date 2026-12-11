package hexletstd.mypet.receiptbook.dto.recipe;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StepDTO {
	private Long id;
	private int stepNumber;
	private String description;
}
