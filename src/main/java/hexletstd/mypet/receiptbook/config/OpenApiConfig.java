package hexletstd.mypet.receiptbook.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация OpenAPI/Swagger.
 * <p>
 * Добавляет описание API и Bearer-схему авторизации, чтобы в Swagger UI
 * можно было передавать JWT из ответа {@code POST /api/auth/login}.
 */
@Configuration
public class OpenApiConfig {
	private static final String SECURITY_SCHEME_NAME = "bearerAuth";

	@Bean
	public OpenAPI openAPI() {
		return new OpenAPI()
			.info(new Info()
		 	.title("ReceiptBook API")
		  .version("1.0")
		  .description("API для книг рецептов, рецептов, тегов и ингредиентов")
		 )
		 .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
		 .components(new Components()
		 	.addSecuritySchemes(
				  SECURITY_SCHEME_NAME,
				  new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
		  )
		 );
	}
}
