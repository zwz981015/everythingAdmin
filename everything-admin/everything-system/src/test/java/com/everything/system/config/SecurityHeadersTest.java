package com.everything.system.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@DisplayName("安全响应头测试")
class SecurityHeadersTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    @DisplayName("所有API响应应包含基础安全头")
    class BasicSecurityHeaders {

        @Test
        @DisplayName("响应应包含 X-Content-Type-Options: nosniff")
        void shouldIncludeNoSniff() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        }

        @Test
        @DisplayName("响应应包含 Referrer-Policy")
        void shouldIncludeReferrerPolicy() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(header().string("Referrer-Policy",
                            containsString("strict-origin-when-cross-origin")));
        }

        @Test
        @DisplayName("响应应包含 X-Frame-Options: SAMEORIGIN")
        void shouldIncludeFrameOptions() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"));
        }

        @Test
        @DisplayName("响应应包含 Permissions-Policy 限制敏感功能")
        void shouldIncludePermissionsPolicy() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(header().exists("Permissions-Policy"));
        }

        @Test
        @DisplayName("响应应包含 X-Permitted-Cross-Domain-Policies: none")
        void shouldIncludeCrossDomainPolicy() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(header().string("X-Permitted-Cross-Domain-Policies", "none"));
        }
    }

    @Nested
    @DisplayName("响应应包含 HSTS 和 CSP 安全头")
    class AdvancedSecurityHeaders {

        @Test
        @DisplayName("响应应包含 Strict-Transport-Security")
        void shouldIncludeHsts() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(header().string("Strict-Transport-Security",
                            containsString("max-age=31536000")));
        }

        @Test
        @DisplayName("响应应包含 Content-Security-Policy")
        void shouldIncludeCsp() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(header().string("Content-Security-Policy",
                            containsString("default-src 'self'")));
        }
    }

    @Nested
    @DisplayName("敏感端点应设置防缓存头")
    class CacheControlHeaders {

        @Test
        @DisplayName("/auth/login 响应不应被缓存")
        void loginResponse_shouldNotBeCached() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(header().string("Cache-Control",
                            containsString("no-store")));
        }
    }
}
