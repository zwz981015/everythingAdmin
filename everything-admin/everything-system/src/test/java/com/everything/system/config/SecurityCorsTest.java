package com.everything.system.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@DisplayName("CORS安全配置测试")
class SecurityCorsTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    @DisplayName("CORS不应允许任意来源携带凭证")
    class CorsOriginRestriction {

        @Test
        @DisplayName("未授权来源的CORS预检请求应被拒绝(403)")
        void unknownOrigin_shouldBeRejected() throws Exception {
            mockMvc.perform(options("/auth/login")
                            .header("Origin", "http://evil.com")
                            .header("Access-Control-Request-Method", "POST")
                            .header("Access-Control-Request-Headers", "Content-Type"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("未授权来源的POST请求不应返回Access-Control-Allow-Origin")
        void unknownOriginPost_shouldNotGetCorsAllowOrigin() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .header("Origin", "http://evil.com")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
        }
    }

    @Nested
    @DisplayName("已配置来源的CORS请求应正常通过")
    class AllowedOriginRequests {

        @Test
        @DisplayName("localhost:5173的预检请求应返回200并包含CORS头")
        void allowedOrigin_preflight_shouldSucceed() throws Exception {
            mockMvc.perform(options("/auth/login")
                            .header("Origin", "http://localhost:5173")
                            .header("Access-Control-Request-Method", "POST")
                            .header("Access-Control-Request-Headers", "Content-Type"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin",
                            "http://localhost:5173"));
        }

        @Test
        @DisplayName("localhost:5173的POST请求应返回CORS头")
        void allowedOrigin_post_shouldHaveCorsHeaders() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .header("Origin", "http://localhost:5173")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(header().string("Access-Control-Allow-Origin",
                            "http://localhost:5173"));
        }
    }
}
