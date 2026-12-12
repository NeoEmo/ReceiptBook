package hexletstd.mypet.receiptbook.config;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки аутентификации: время жизни токенов, cookie и очистки сессий.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.auth")
public class AuthProperties {
	/**
	 * Время жизни access-токена JWT.
	 */
	private Duration accessTokenTtl = Duration.ofMinutes(15);
	/**
	 * Время жизни refresh-токена.
	 */
	private Duration refreshTokenTtl = Duration.ofDays(30);
	/**
	 * Признак установки флага {@code Secure} у refresh-cookie.
	 */
	private boolean refreshCookieSecure;
	/**
	 * Настройки Google-входа.
	 */
	private Google google = new Google();
	/**
	 * CRON-выражение для очистки просроченных refresh-токенов.
	 */
	private String refreshCleanupCron = "0 0 3 * * *";

	/**
	 * Параметры OAuth-клиента Google.
	 */
	@Getter
	@Setter
	public static class Google {
		/**
		 * Публичный client id Google OAuth.
		 */
		private String clientId;
	}
}
