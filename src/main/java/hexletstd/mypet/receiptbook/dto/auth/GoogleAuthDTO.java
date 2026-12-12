package hexletstd.mypet.receiptbook.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Запрос на вход через Google.
 */
@Getter
@Setter
public class GoogleAuthDTO {
	/**
	 * ID token, полученный от Google Identity Services.
	 */
	@NotBlank private String idToken;
}
