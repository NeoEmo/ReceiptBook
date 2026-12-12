package hexletstd.mypet.receiptbook.dto.user;

import hexletstd.mypet.receiptbook.validation.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCreateDTO {
	@NotBlank private String fullName;
	@NotBlank @Email private String email;
	@NotBlank @ValidPassword
	private String password;
}
