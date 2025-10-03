package com.citibank.minibank;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MiniBankApplicationTest {

    @Test
    void contextLoads() {
        // This test verifies that the Spring context loads successfully
        // without any configuration issues or missing dependencies
    }

    @Test
    void mainMethodTest() {
        // Test that the main method can be called without throwing exceptions
        String[] args = {};
        assertDoesNotThrow(() -> {
            // We don't actually run the full application to avoid conflicts
            // but we test that the main method exists and is callable
            MiniBankApplication.main(args);
        });
    }
}