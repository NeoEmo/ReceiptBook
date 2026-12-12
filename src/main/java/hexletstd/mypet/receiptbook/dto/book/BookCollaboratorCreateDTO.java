package hexletstd.mypet.receiptbook.dto.book;

import hexletstd.mypet.receiptbook.model.enums.BookPermission;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookCollaboratorCreateDTO {
	@NotBlank @Email private String email;
	@NotEmpty private Set<BookPermission> permissions;
}
