package hexletstd.mypet.receiptbook.config;

import java.time.Duration;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * Создание refresh-cookie с безопасными атрибутами.
 */
@Component
public class RefreshCookie {
	/**
	 * Имя cookie с refresh-токеном.
	 */
	public static final String NAME = "refresh_token";
	/**
	 * Путь, на котором доступна cookie.
	 */
	public static final String PATH = "/api/auth";
	private final AuthProperties authProperties;

	public RefreshCookie(AuthProperties authProperties) {
		this.authProperties = authProperties;
	}

	/**
	 * Создаёт cookie с новым refresh-токеном.
	 *
	 * @param value значение токена
	 * @return готовая cookie
	 */
	public ResponseCookie create(String value) {
		return ResponseCookie
			.from(NAME, value)
		 .httpOnly(true)
		 .secure(authProperties.isRefreshCookieSecure())
		 .sameSite("Strict")
		 .path(PATH)
		 .maxAge(authProperties.getRefreshTokenTtl())
		 .build();
	}

	/**
	 * Создаёт cookie, удаляющую refresh-токен на клиенте.
	 *
	 * @return cookie с нулевым временем жизни
	 */
	public ResponseCookie clear() {
		return ResponseCookie
			.from(NAME, "")
		 .httpOnly(true)
		 .secure(authProperties.isRefreshCookieSecure())
		 .sameSite("Strict")
		 .path(PATH)
		 .maxAge(Duration.ZERO)
		 .build();
	}
}
