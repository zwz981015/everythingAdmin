package com.everything.system.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@DisplayName("端点认证安全测试")
class SecurityEndpointAuthTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    @DisplayName("未认证请求应被拒绝 (401 或 403)")
    class UnauthenticatedRequests {

        @Test
        @DisplayName("GET /system/user/list 无Token应被拒绝")
        void userList_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/user/list"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /system/role/list 无Token应被拒绝")
        void roleList_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/role/list"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /system/menu/list 无Token应被拒绝")
        void menuList_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/menu/list"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /system/dept/list 无Token应被拒绝")
        void deptList_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/dept/list"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /system/permission/list 无Token应被拒绝")
        void permissionList_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/permission/list"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /system/log-login/page 无Token应被拒绝")
        void logLogin_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/log-login/page"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /system/log-operation/page 无Token应被拒绝")
        void logOperation_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/log-operation/page"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /system/dict/list 无Token应被拒绝")
        void dictList_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/dict/list"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /system/config/list 无Token应被拒绝")
        void configList_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/config/list"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /system/job/list 无Token应被拒绝")
        void jobList_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/job/list"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /system/gen/list 无Token应被拒绝")
        void genList_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/system/gen/list"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }

        @Test
        @DisplayName("GET /dashboard 无Token应被拒绝")
        void dashboard_shouldRequireAuth() throws Exception {
            mockMvc.perform(get("/dashboard"))
                    .andExpect(status().is(anyOf(is(401), is(403))));
        }
    }

    @Nested
    @DisplayName("公开端点无需认证")
    class PublicEndpoints {

        @Test
        @DisplayName("POST /auth/login 应可公开访问 (非401/403)")
        void login_shouldBePublic() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType("application/json")
                            .content("{\"username\":\"test\",\"password\":\"test\"}"))
                    .andExpect(status().is(anyOf(is(200), is(400))));
        }

        @Test
        @DisplayName("GET /system/captcha/image 应可公开访问")
        void captcha_shouldBePublic() throws Exception {
            mockMvc.perform(get("/system/captcha/image"))
                    .andExpect(status().is2xxSuccessful());
        }
    }
}
