package hexletstd.mypet.receiptbook.security;

import hexletstd.mypet.receiptbook.config.AuthProperties;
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
	private final JwtEncoder encoder;
	private final AuthProperties authProperties;

	public JWTUtils(JwtEncoder encoder, AuthProperties authProperties) {
		this.encoder = encoder;
		this.authProperties = authProperties;
	}

	public TokenDTO generateToken(User user) {
		Instant now = Instant.now();
		long expirationSeconds = Math.max(1, authProperties.getAccessTokenTtl().toSeconds());
		Role role = user.getRole() == null ? Role.USER : user.getRole();

		JwtClaimsSet claims = JwtClaimsSet
			.builder()
		 .issuer("receiptbook")
		 .issuedAt(now)
		 .expiresAt(now.plusSeconds(expirationSeconds))
		 .subject(String.valueOf(user.getId()))
		 .claim("email", user.getEmail())
		 .claim("roles", List.of(role.name()))
		 .build();

		TokenDTO token = new TokenDTO();
		token.setToken(encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue());
		token.setTokenType("Bearer");
		token.setExpiresIn(expirationSeconds);
		return token;
	}
}
