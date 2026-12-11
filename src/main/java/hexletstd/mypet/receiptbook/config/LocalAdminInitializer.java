package hexletstd.mypet.receiptbook.config;

import hexletstd.mypet.receiptbook.service.AdminBootstrapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Создаёт администратора для локального профиля с дефолтными учётными данными.
 * <p>
 * Это удобно для разработки, но небезопасно для production. В профиле {@code web}
 * используются обязательные переменные окружения {@code APP_ADMIN_EMAIL}
 * и {@code APP_ADMIN_PASSWORD}.
 */
@Slf4j
@Component
@Profile("local")
public class LocalAdminInitializer implements ApplicationRunner {
	private final AdminBootstrapService adminBootstrapService;
	private final String email;
	private final String password;

	public LocalAdminInitializer(
			AdminBootstrapService adminBootstrapService,
			@Value("${app.admin.email:admin@admin.com}") String email,
			@Value("${app.admin.password:admin}") String password
	) {
		this.adminBootstrapService = adminBootstrapService;
		this.email = email;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments args) {
		log.warn("Используются локальные дефолтные учётные данные администратора; не используйте в production");
		adminBootstrapService.createIfMissing(email, password);
	}
}
