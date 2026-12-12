package hexletstd.mypet.receiptbook.config;

import java.util.Collection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * Декодер Google ID token.
 * <p>
 * Проверяет подпись через публичные JWKS Google, срок действия, issuer
 * и audience, равный настроенному client id.
 */
@Configuration
public class GoogleJwtConfig {
	private static final String GOOGLE_JWK_SET_URI = "https://www.googleapis.com/oauth2/v3/certs";

	/**
	 * Создаёт декодер Google ID token.
	 *
	 * @param authProperties настройки аутентификации
	 * @return декодер с проверкой Google-issuer и audience
	 */
	@Bean("googleJwtDecoder")
	public JwtDecoder googleJwtDecoder(AuthProperties authProperties) {
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(GOOGLE_JWK_SET_URI).build();

		OAuth2TokenValidator<Jwt> issuer = new JwtClaimValidator<>("iss", iss -> "https://accounts.google.com"
					.equals(iss)
				|| "accounts.google.com".equals(iss));
		OAuth2TokenValidator<Jwt> audience =
				new JwtClaimValidator<>("aud", aud -> audienceMatches(aud, authProperties.getGoogle().getClientId()));

		decoder.setJwtValidator(
				new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefault(), issuer, audience)
		);
		return decoder;
	}

	private static boolean audienceMatches(Object audience, String clientId) {
		if (clientId == null || clientId.isBlank()) {
			return false;
		}
		if (audience instanceof Collection<?> values) {
			return values.contains(clientId);
		}
		return clientId.equals(audience);
	}
}
