package com.everything.system.controller;

import com.everything.system.entity.SysFormData;
import com.everything.system.service.SysFormDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("SysFormDataController 自定义表单数据控制器")
class SysFormDataControllerTest {

    private MockMvc mockMvc;
    private SysFormDataService sysFormDataService;

    @BeforeEach
    void setUp() {
        sysFormDataService = mock(SysFormDataService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new SysFormDataController(sysFormDataService)).build();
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
    @DisplayName("DELETE /system/form/data/batch 空列表返回错误")
    void batchDelete_emptyList() throws Exception {
        doThrow(new RuntimeException("请选择要删除的数据"))
                .when(sysFormDataService).batchDelete(anyList());

        mockMvc.perform(delete("/system/form/data/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }
}
