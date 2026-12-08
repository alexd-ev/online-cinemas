package com.alexd.cinemas;

import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OnlineCinemasApplicationTests {
    @Test
    void contextLoads() {
    }

    @Test
    void main_should_startTheApplication() {
        String[] args = { "--test" };

        try (MockedStatic<SpringApplication> application = mockStatic(SpringApplication.class)) {
            OnlineCinemasApplication.main(args);

            application.verify(() -> SpringApplication.run(OnlineCinemasApplication.class, args));
        }
    }
}
