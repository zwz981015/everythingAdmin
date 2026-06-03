package com.everything.system.controller;

import com.everything.common.exception.GlobalExceptionHandler;
import com.everything.common.exception.ServiceException;
import com.everything.system.service.SysFormDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("SysFormDataController 自定义表单数据控制器")
class SysFormDataControllerTest {

    private MockMvc mockMvc;
    private SysFormDataService sysFormDataService;

    @BeforeEach
    void setUp() {
        sysFormDataService = mock(SysFormDataService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new SysFormDataController(sysFormDataService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("DELETE /system/form/data/batch 批量删除表单数据成功")
    void batchDelete_success() throws Exception {
        doNothing().when(sysFormDataService).batchDelete(anyList());

        mockMvc.perform(delete("/system/form/data/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1,2,3]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("批量删除成功"));
    }

    @Test
    @DisplayName("DELETE /system/form/data/batch 空列表返回业务错误")
    void batchDelete_emptyList() throws Exception {
        doThrow(new ServiceException("请选择要删除的数据"))
                .when(sysFormDataService).batchDelete(anyList());

        mockMvc.perform(delete("/system/form/data/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("请选择要删除的数据"));
    }

    // ===== create 端点校验测试 =====

    @Test
    @DisplayName("POST /system/form/data 校验失败时返回 400 错误")
    void create_validationFailed_returns400() throws Exception {
        doThrow(new ServiceException(400, "必填字段不能为空: name"))
                .when(sysFormDataService).validateDataJson(anyLong(), anyString());

        mockMvc.perform(post("/system/form/data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"formId\":1,\"dataJson\":\"{}\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("必填字段不能为空: name"));
    }

    @Test
    @DisplayName("POST /system/form/data 调用 validateDataJson 进行校验")
    void create_callsValidation() throws Exception {
        doNothing().when(sysFormDataService).validateDataJson(anyLong(), anyString());
        when(sysFormDataService.save(any())).thenReturn(true);

        mockMvc.perform(post("/system/form/data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"formId\":1,\"dataJson\":\"{\\\"name\\\":\\\"张三\\\"}\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(sysFormDataService).validateDataJson(eq(1L), eq("{\"name\":\"张三\"}"));
    }
}
