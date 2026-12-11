package hexletstd.mypet.receiptbook;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Проверяет, что контекст Spring Boot поднимается в тестовом профиле.
 * <p>
 * Используется H2 in-memory и отключённый bootstrap администратора,
 * поэтому тест не требует Docker и не затрагивает локальную базу.
 */
@SpringBootTest
@ActiveProfiles("test")
class ReceiptBookApplicationTests {
	@Test
	void contextLoads() {}
}
