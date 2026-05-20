package com.everything.system.controller;

import com.everything.system.entity.Dict;
import com.everything.system.entity.DictItem;
import com.everything.system.service.DictService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("DictController 数据字典控制器")
class DictControllerTest {

    private MockMvc mockMvc;
    private DictService dictService;

    @BeforeEach
    void setUp() {
        dictService = mock(DictService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new DictController(dictService)).build();
    }

    @Test
    @DisplayName("GET /system/dict/list 返回所有字典列表")
    void list_success() throws Exception {
        Dict dict = new Dict();
        dict.setId(1L);
        dict.setName("性别");
        when(dictService.list()).thenReturn(List.of(dict));

        mockMvc.perform(get("/system/dict/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("性别"));
    }

    @Test
    @DisplayName("GET /system/dict/{id} 根据ID查询字典")
    void getById_success() throws Exception {
        Dict dict = new Dict();
        dict.setId(1L);
        dict.setType("gender");
        when(dictService.getById(1L)).thenReturn(dict);

        mockMvc.perform(get("/system/dict/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.type").value("gender"));
    }

    @Test
    @DisplayName("GET /system/dict/items/{code} 根据编码获取字典项")
    void getItemsByCode_success() throws Exception {
        DictItem item = new DictItem();
        item.setId(1L);
        item.setLabel("男");
        item.setValue("1");
        when(dictService.getItemsByCode("gender")).thenReturn(List.of(item));

        mockMvc.perform(get("/system/dict/items/gender"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].label").value("男"));
    }

    @Test
    @DisplayName("POST /system/dict 创建字典成功")
    void create_success() throws Exception {
        doNothing().when(dictService).create(any());

        mockMvc.perform(post("/system/dict")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"状态\",\"type\":\"status\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));
    }

    @Test
    @DisplayName("PUT /system/dict 更新字典成功")
    void update_success() throws Exception {
        doNothing().when(dictService).update(any());

        mockMvc.perform(put("/system/dict")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"name\":\"更新字典\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));
    }

    @Test
    @DisplayName("DELETE /system/dict/{id} 删除字典成功")
    void delete_success() throws Exception {
        doNothing().when(dictService).delete(1L);

        mockMvc.perform(delete("/system/dict/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    @DisplayName("POST /system/dict/item 创建字典项成功")
    void createItem_success() throws Exception {
        doNothing().when(dictService).createItem(any());

        mockMvc.perform(post("/system/dict/item")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dictId\":1,\"label\":\"启用\",\"value\":\"1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));
    }

    @Test
    @DisplayName("DELETE /system/dict/item/{id} 删除字典项成功")
    void deleteItem_success() throws Exception {
        doNothing().when(dictService).deleteItem(1L);

        mockMvc.perform(delete("/system/dict/item/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }
}
