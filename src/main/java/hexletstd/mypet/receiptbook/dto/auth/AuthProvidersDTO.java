package hexletstd.mypet.receiptbook.dto.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

/**
 * Публичная конфигурация доступных провайдеров входа.
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthProvidersDTO {
	/**
	 * Параметры Google-входа; {@code null}, если провайдер не настроен.
	 */
	private GoogleProviderDTO google;

	/**
	 * Публичные параметры Google OAuth-клиента.
	 */
	@Getter
	@Setter
	public static class GoogleProviderDTO {
		/**
		 * Client id для Google Identity Services.
		 */
		private String clientId;
	}
}
