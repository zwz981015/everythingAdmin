package com.everything.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.LogLogin;
import com.everything.system.service.LogLoginService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("LogLoginController 登录日志控制器")
class LogLoginControllerTest {

    private MockMvc mockMvc;
    private LogLoginService logLoginService;

    @BeforeEach
    void setUp() {
        logLoginService = mock(LogLoginService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new LogLoginController(logLoginService)).build();
    }

    @Test
    @DisplayName("GET /system/log-login/page 分页查询登录日志")
    void page_success() throws Exception {
        IPage<LogLogin> page = new Page<>(1, 10);
        when(logLoginService.page(eq(1), eq(10), isNull(), isNull())).thenReturn(page);

        mockMvc.perform(get("/system/log-login/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /system/log-login/page 支持按用户名和状态过滤")
    void page_withFilters() throws Exception {
        IPage<LogLogin> page = new Page<>(1, 10);
        when(logLoginService.page(eq(1), eq(10), eq("admin"), eq("1"))).thenReturn(page);

        mockMvc.perform(get("/system/log-login/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("username", "admin")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
