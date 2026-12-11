package hexletstd.mypet.receiptbook.security;

import hexletstd.mypet.receiptbook.dto.auth.TokenDTO;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.model.enums.Role;
import java.time.Instant;
import java.util.List;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
public class JWTUtils {
	public static final long EXPIRATION_SECONDS = 3600;
	private final JwtEncoder encoder;

	public JWTUtils(JwtEncoder encoder) {
		this.encoder = encoder;
	}

	public TokenDTO generateToken(User user) {
		Instant now = Instant.now();
		Role role = user.getRole() == null ? Role.USER : user.getRole();

		JwtClaimsSet claims = JwtClaimsSet
			.builder()
		 .issuer("receiptbook")
		 .issuedAt(now)
		 .expiresAt(now.plusSeconds(EXPIRATION_SECONDS))
		 .subject(String.valueOf(user.getId()))
		 .claim("email", user.getEmail())
		 .claim("roles", List.of(role.name()))
		 .build();

		TokenDTO token = new TokenDTO();
		token.setToken(encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue());
		token.setTokenType("Bearer");
		token.setExpiresIn(EXPIRATION_SECONDS);
		return token;
	}
}
