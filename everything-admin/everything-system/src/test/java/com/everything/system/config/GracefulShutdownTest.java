package com.everything.system.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
@DisplayName("优雅关闭配置")
class GracefulShutdownTest {

    @Autowired
    private Environment environment;

    @Nested
    @DisplayName("shutdown 配置")
    class ShutdownConfig {

        @Test
        @DisplayName("server.shutdown 应为 graceful")
        void shutdownMode_isGraceful() {
            String mode = environment.getProperty("server.shutdown");
            assertEquals("graceful", mode, "server.shutdown 应配置为 graceful");
        }

        @Test
        @DisplayName("spring.lifecycle.timeout-per-shutdown-phase 应已配置")
        void timeoutPerShutdownPhase_isConfigured() {
            String timeout = environment.getProperty("spring.lifecycle.timeout-per-shutdown-phase");
            assertNotNull(timeout, "timeout-per-shutdown-phase 应已配置");
        }

        @Test
        @DisplayName("timeout-per-shutdown-phase 应至少为 10 秒")
        void timeoutPerShutdownPhase_atLeast10Seconds() {
            String timeout = environment.getProperty("spring.lifecycle.timeout-per-shutdown-phase");
            assertNotNull(timeout);
            String seconds = timeout.replaceAll("[^0-9]", "");
            long secs = Long.parseLong(seconds);
            assertTrue(secs >= 10,
                    "timeout-per-shutdown-phase 应至少为 10 秒（当前: " + secs + " 秒）");
        }
    }
}
