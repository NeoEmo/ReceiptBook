package hexletstd.mypet.receiptbook.dto.proposal;

import hexletstd.mypet.receiptbook.dto.recipe.RecipePatchDTO;
import hexletstd.mypet.receiptbook.model.enums.ProposalStatus;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProposalDTO {
	private Long id;
	private Long recipeId;
	private String recipeTitle;
	private Long proposerId;
	private String proposerName;
	private Long baseVersion;
	private RecipePatchDTO payload;
	private ProposalStatus status;
	private String comment;
	private Instant createdAt;
	private Instant decidedAt;
	private Long decidedById;
	private String decidedByName;
}
