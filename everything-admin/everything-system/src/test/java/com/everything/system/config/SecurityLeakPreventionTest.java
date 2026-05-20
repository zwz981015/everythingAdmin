package com.everything.system.config;

import com.everything.common.security.SecurityUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("安全漏洞防护测试")
class SecurityLeakPreventionTest {

    @Nested
    @DisplayName("Token 脱敏")
    class TokenMasking {

        @Test
        @DisplayName("正常 JWT token 应被脱敏，仅保留前8位")
        void shouldMaskJwtToken() {
            String token = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.dozjgN";
            String masked = SecurityUtils.maskToken(token);
            assertNotNull(masked);
            assertTrue(masked.startsWith(token.substring(0, 8)));
            assertTrue(masked.endsWith("***"));
            assertEquals(11, masked.length());
        }

        @Test
        @DisplayName("短 token（小于8位）返回 ***")
        void shouldMaskShortToken() {
            assertEquals("***", SecurityUtils.maskToken("abc"));
        }

        @Test
        @DisplayName("null token 返回 ***")
        void shouldHandleNullToken() {
            assertEquals("***", SecurityUtils.maskToken(null));
        }

        @Test
        @DisplayName("空 token 返回 ***")
        void shouldHandleEmptyToken() {
            assertEquals("***", SecurityUtils.maskToken(""));
        }
    }
}
