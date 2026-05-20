package com.everything.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.LogOperation;
import com.everything.system.service.LogOperationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("LogOperationController 操作日志控制器")
class LogOperationControllerTest {

    private MockMvc mockMvc;
    private LogOperationService logOperationService;

    @BeforeEach
    void setUp() {
        logOperationService = mock(LogOperationService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new LogOperationController(logOperationService)).build();
    }

    @Test
    @DisplayName("GET /system/log-operation/page 分页查询操作日志")
    void page_success() throws Exception {
        IPage<LogOperation> page = new Page<>(1, 10);
        when(logOperationService.page(eq(1), eq(10), isNull(), isNull(), isNull())).thenReturn(page);

        mockMvc.perform(get("/system/log-operation/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /system/log-operation/page 支持按用户名、操作和状态过滤")
    void page_withFilters() throws Exception {
        IPage<LogOperation> page = new Page<>(1, 10);
        when(logOperationService.page(eq(1), eq(10), eq("admin"), eq("删除用户"), eq(1))).thenReturn(page);

        mockMvc.perform(get("/system/log-operation/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("username", "admin")
                        .param("operation", "删除用户")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
