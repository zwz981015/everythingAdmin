package com.everything.system.controller;

import com.everything.common.exception.GlobalExceptionHandler;
import com.everything.common.exception.ServiceException;
import com.everything.system.service.SysFormDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("SysFormDataController 导出端点测试")
class SysFormDataControllerExportTest {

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
    @DisplayName("GET /system/form/data/export?formId=1 返回 xlsx 下载")
    void export_withFormId_returnsXlsx() throws Exception {
        byte[] excelBytes = new byte[]{0x50, 0x4B, 0x03, 0x04};
        when(sysFormDataService.exportToExcel(1L)).thenReturn(excelBytes);

        mockMvc.perform(get("/system/form/data/export").param("formId", "1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().exists("Content-Disposition"))
                .andExpect(content().bytes(excelBytes));

        verify(sysFormDataService).exportToExcel(1L);
    }

    @Test
    @DisplayName("GET /system/form/data/export 无 formId 时不报错")
    void export_withoutFormId_succeeds() throws Exception {
        byte[] excelBytes = new byte[]{0x50, 0x4B};
        when(sysFormDataService.exportToExcel(null)).thenReturn(excelBytes);

        mockMvc.perform(get("/system/form/data/export"))
                .andExpect(status().isOk())
                .andExpect(content().bytes(excelBytes));
    }

    @Test
    @DisplayName("GET /system/form/data/export 表单不存在时返回错误")
    void export_formNotFound_returnsError() throws Exception {
        when(sysFormDataService.exportToExcel(999L))
                .thenThrow(new ServiceException("表单不存在"));

        mockMvc.perform(get("/system/form/data/export").param("formId", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("表单不存在"));
    }
}
