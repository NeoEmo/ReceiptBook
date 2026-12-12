package hexletstd.mypet.receiptbook.dto.book;

import hexletstd.mypet.receiptbook.model.enums.BookPermission;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookCollaboratorDTO {
	private Long id;
	private Long userId;
	private String fullName;
	private String email;
	private Set<BookPermission> permissions;
}
