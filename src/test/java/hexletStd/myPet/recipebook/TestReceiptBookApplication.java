package hexletStd.myPet.recipebook;

import org.springframework.boot.SpringApplication;

public class TestReceiptBookApplication {

    public static void main(String[] args) {
        SpringApplication.from(ReceiptBookApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
