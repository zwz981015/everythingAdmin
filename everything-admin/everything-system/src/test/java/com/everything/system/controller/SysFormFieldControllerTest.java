package com.everything.system.controller;

import com.everything.common.exception.GlobalExceptionHandler;
import com.everything.system.service.SysFormFieldService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("SysFormFieldController 表单字段控制器")
class SysFormFieldControllerTest {

    private MockMvc mockMvc;
    private SysFormFieldService sysFormFieldService;

    @BeforeEach
    void setUp() {
        sysFormFieldService = mock(SysFormFieldService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new SysFormFieldController(sysFormFieldService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ===== countDataByFormId 端点测试 =====

    @Test
    @DisplayName("GET /system/form/field/count/{formId} 返回数据条数")
    void countDataByFormId_returnsCount() throws Exception {
        when(sysFormFieldService.countDataByFormId(1L)).thenReturn(42L);

        mockMvc.perform(get("/system/form/field/count/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(42));

        verify(sysFormFieldService).countDataByFormId(eq(1L));
    }

    @Test
    @DisplayName("GET /system/form/field/count/{formId} 无数据时返回 0")
    void countDataByFormId_noData_returnsZero() throws Exception {
        when(sysFormFieldService.countDataByFormId(99L)).thenReturn(0L);

        mockMvc.perform(get("/system/form/field/count/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(0));
    }
}
