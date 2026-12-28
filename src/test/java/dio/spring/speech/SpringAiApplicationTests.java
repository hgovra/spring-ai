package dio.spring.speech;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:speech",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.ai.openai.api-key=teste"
})
class SpringAiApplicationTests {

    @Test
    void contextLoads() {
    }

}