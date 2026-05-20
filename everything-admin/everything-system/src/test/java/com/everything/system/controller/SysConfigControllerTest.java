package com.everything.system.controller;

import com.everything.system.entity.SysConfig;
import com.everything.system.service.SysConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("SysConfigController 系统配置控制器")
class SysConfigControllerTest {

    private MockMvc mockMvc;
    private SysConfigService sysConfigService;

    @BeforeEach
    void setUp() {
        sysConfigService = mock(SysConfigService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new SysConfigController(sysConfigService)).build();
    }

    @Test
    @DisplayName("GET /system/config/list 返回配置列表")
    void list_success() throws Exception {
        SysConfig config = new SysConfig();
        config.setId(1L);
        config.setConfigKey("app.name");
        config.setConfigValue("EverythingAdmin");
        when(sysConfigService.list()).thenReturn(List.of(config));

        mockMvc.perform(get("/system/config/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].configKey").value("app.name"));
    }

    @Test
    @DisplayName("GET /system/config/{id} 根据ID查询配置")
    void getById_success() throws Exception {
        SysConfig config = new SysConfig();
        config.setId(1L);
        config.setConfigKey("app.name");
        when(sysConfigService.getById(1L)).thenReturn(config);

        mockMvc.perform(get("/system/config/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.configKey").value("app.name"));
    }

    @Test
    @DisplayName("GET /system/config/key/{configKey} 根据key获取配置值")
    void getByKey_success() throws Exception {
        when(sysConfigService.getByKey("app.name")).thenReturn("EverythingAdmin");

        mockMvc.perform(get("/system/config/key/app.name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("EverythingAdmin"));
    }

    @Test
    @DisplayName("GET /system/config/all 获取所有配置Map")
    void getAllConfigs_success() throws Exception {
        when(sysConfigService.getAllConfigs()).thenReturn(Map.of("app.name", "EverythingAdmin"));

        mockMvc.perform(get("/system/config/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data['app.name']").value("EverythingAdmin"));
    }

    @Test
    @DisplayName("POST /system/config 创建配置成功")
    void create_success() throws Exception {
        when(sysConfigService.save(any())).thenReturn(true);

        mockMvc.perform(post("/system/config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"configKey\":\"new.key\",\"configValue\":\"value\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("PUT /system/config 更新配置成功")
    void update_success() throws Exception {
        when(sysConfigService.updateById(any())).thenReturn(true);

        mockMvc.perform(put("/system/config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"configValue\":\"newValue\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("PUT /system/config/value/{configKey} 更新配置值成功")
    void updateValue_success() throws Exception {
        doNothing().when(sysConfigService).updateValue("app.name", "NewValue");

        mockMvc.perform(put("/system/config/value/app.name")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"configValue\":\"NewValue\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("DELETE /system/config/{id} 删除配置成功")
    void delete_success() throws Exception {
        when(sysConfigService.removeById(1L)).thenReturn(true);

        mockMvc.perform(delete("/system/config/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
