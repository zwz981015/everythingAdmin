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

@DisplayName("SysFormDataController 公开提交端点")
class SysFormDataPublicTest {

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
    @DisplayName("POST /system/form/data/public 公开提交成功")
    void publicSubmit_success() throws Exception {
        doNothing().when(sysFormDataService).validateDataJson(anyLong(), anyString());
        when(sysFormDataService.save(any())).thenReturn(true);

        mockMvc.perform(post("/system/form/data/public")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"formId\":1,\"dataJson\":\"{\\\"name\\\":\\\"张三\\\"}\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(sysFormDataService).validateDataJson(eq(1L), eq("{\"name\":\"张三\"}"));
        verify(sysFormDataService).save(any());
    }

    @Test
    @DisplayName("POST /system/form/data/public 校验失败返回400")
    void publicSubmit_validationFailed_returns400() throws Exception {
        doThrow(new ServiceException(400, "必填字段不能为空: name"))
                .when(sysFormDataService).validateDataJson(anyLong(), anyString());

        mockMvc.perform(post("/system/form/data/public")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"formId\":1,\"dataJson\":\"{}\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("必填字段不能为空: name"));
    }
}
