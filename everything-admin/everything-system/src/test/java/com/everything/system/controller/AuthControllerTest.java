package com.everything.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.LogLogin;
import com.everything.system.service.AuthService;
import com.everything.system.service.LogLoginService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("AuthController 认证控制器")
class AuthControllerTest {

    private MockMvc mockMvc;
    private AuthService authService;
    private LogLoginService logLoginService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        authService = mock(AuthService.class);
        logLoginService = mock(LogLoginService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(authService, logLoginService)).build();
    }

    @Test
    @DisplayName("POST /auth/login 登录成功返回 token 和 code 200")
    void login_success() throws Exception {
        Map<String, Object> loginResult = new LinkedHashMap<>();
        loginResult.put("token", "test-jwt-token");
        loginResult.put("userInfo", Collections.singletonMap("username", "admin"));
        when(authService.login(eq("admin"), eq("admin123"), isNull(), isNull()))
                .thenReturn(loginResult);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("登录成功"))
                .andExpect(jsonPath("$.data.token").value("test-jwt-token"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("POST /auth/login 仅用户名密码也可登录成功")
    void login_onlyUsernamePassword_success() throws Exception {
        Map<String, Object> loginResult = new LinkedHashMap<>();
        loginResult.put("token", "test-jwt-token");
        when(authService.login(eq("admin"), eq("admin123"), isNull(), isNull()))
                .thenReturn(loginResult);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("POST /auth/logout 登出成功返回提示信息")
    void logout_success() throws Exception {
        doNothing().when(authService).logout();

        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("登出成功"))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(authService).logout();
    }

    @Test
    @DisplayName("GET /auth/userinfo 返回当前用户信息")
    void getUserInfo_success() throws Exception {
        Map<String, Object> userInfo = new LinkedHashMap<>();
        userInfo.put("userId", 1L);
        userInfo.put("username", "admin");
        userInfo.put("nickname", "管理员");
        userInfo.put("permissions", java.util.Set.of("system:user:list"));
        userInfo.put("menus", java.util.Set.of("/system/user"));
        when(authService.getUserInfo()).thenReturn(userInfo);

        mockMvc.perform(get("/auth/userinfo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.userId").value(1))
                .andExpect(jsonPath("$.data.permissions[0]").value("system:user:list"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("PUT /auth/password 修改密码成功")
    void changePassword_success() throws Exception {
        doNothing().when(authService).changePassword("oldPass1!", "newPass2!");

        mockMvc.perform(put("/auth/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"oldPass1!\",\"newPassword\":\"newPass2!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("密码修改成功"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("PUT /auth/profile 更新个人资料成功")
    void updateProfile_success() throws Exception {
        doNothing().when(authService).updateProfile("新昵称", "test@example.com", "13800138000", "avatar.png", "1");

        mockMvc.perform(put("/auth/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\":\"新昵称\",\"email\":\"test@example.com\",\"phone\":\"13800138000\",\"avatar\":\"avatar.png\",\"gender\":\"1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("资料更新成功"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("PUT /auth/profile 更新部分字段也能成功")
    void updateProfile_partial_success() throws Exception {
        doNothing().when(authService).updateProfile("新昵称", "", "", "", "");

        mockMvc.perform(put("/auth/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\":\"新昵称\",\"email\":\"\",\"phone\":\"\",\"avatar\":\"\",\"gender\":\"\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("资料更新成功"));
    }

    @Test
    @DisplayName("GET /auth/login-log 返回分页登录日志")
    void getLoginLogs_success() throws Exception {
        IPage<LogLogin> page = new Page<>(1, 10);
        when(logLoginService.pageByUserId(isNull(), eq(1), eq(10))).thenReturn(page);

        mockMvc.perform(get("/auth/login-log")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /auth/login-log 使用默认分页参数")
    void getLoginLogs_defaultPagination() throws Exception {
        IPage<LogLogin> page = new Page<>(1, 10);
        when(logLoginService.pageByUserId(isNull(), eq(1), eq(10))).thenReturn(page);

        mockMvc.perform(get("/auth/login-log"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
