package hexletstd.mypet.receiptbook.dto.proposal;

import hexletstd.mypet.receiptbook.dto.recipe.RecipePatchDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProposalCreateDTO {
	@Size(max = 2000) private String comment;
	@NotNull @Valid private RecipePatchDTO payload;
}
