package hexletStd.myPet.recipebook;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ReceiptBookApplicationTests {

    @Test
    void contextLoads() {
    }

}
