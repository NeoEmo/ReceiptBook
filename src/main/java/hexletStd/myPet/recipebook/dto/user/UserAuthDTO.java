package hexletStd.myPet.recipebook.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserAuthDTO {
	@NotBlank @Email private String email;
	@NotBlank private String password;
}
