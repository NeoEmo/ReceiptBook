package hexletstd.mypet.receiptbook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ReceiptBookApplication {
	public static void main(String[] args) {
		SpringApplication.run(ReceiptBookApplication.class, args);
	}
}
