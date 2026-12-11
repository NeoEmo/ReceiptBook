package hexletstd.mypet.receiptbook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Точка входа ReceiptBook.
 * <p>
 * Профиль по умолчанию задаётся в {@code application.yaml} и может быть
 * переопределён через {@code --spring.profiles.active} или переменную окружения.
 */
@SpringBootApplication
@EnableJpaAuditing
public class ReceiptBookApplication {
	public static void main(String[] args) {
		SpringApplication.run(ReceiptBookApplication.class, args);
	}
}
