package hexletstd.mypet.receiptbook.dto.auth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TokenDTO {
	private String token;
	private String tokenType = "Bearer";
	private long expiresIn;
}
