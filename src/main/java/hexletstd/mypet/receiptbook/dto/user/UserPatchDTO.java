package hexletstd.mypet.receiptbook.dto.user;

import lombok.Getter;
import lombok.Setter;
import org.openapitools.jackson.nullable.JsonNullable;

@Getter
@Setter
public class UserPatchDTO {
	private JsonNullable<String> fullName;
	private JsonNullable<String> email;
	private JsonNullable<String> password;
	private JsonNullable<String> currentPassword;
}
