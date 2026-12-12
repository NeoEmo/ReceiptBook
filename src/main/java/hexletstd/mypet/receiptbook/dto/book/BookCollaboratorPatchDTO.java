package hexletstd.mypet.receiptbook.dto.book;

import hexletstd.mypet.receiptbook.model.enums.BookPermission;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookCollaboratorPatchDTO {
	@NotEmpty private Set<BookPermission> permissions;
}
