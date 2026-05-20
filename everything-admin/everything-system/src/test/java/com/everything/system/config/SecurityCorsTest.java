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
        @DisplayName("未授权来源不应获得Access-Control-Allow-Origin响应头")
        void unknownOrigin_shouldNotGetCorsAllowOrigin() throws Exception {
            mockMvc.perform(options("/auth/login")
                            .header("Origin", "http://evil.com")
                            .header("Access-Control-Request-Method", "POST")
                            .header("Access-Control-Request-Headers", "Content-Type"))
                    .andExpect(status().isOk())
                    .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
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
    @DisplayName("预检请求(OPTIONS)应正常响应")
    class PreflightHandling {

        @Test
        @DisplayName("OPTIONS预检请求应返回200")
        void preflight_shouldReturn200() throws Exception {
            mockMvc.perform(options("/auth/login")
                            .header("Origin", "http://localhost:5173")
                            .header("Access-Control-Request-Method", "POST")
                            .header("Access-Control-Request-Headers", "Content-Type"))
                    .andExpect(status().isOk());
        }
    }
}
