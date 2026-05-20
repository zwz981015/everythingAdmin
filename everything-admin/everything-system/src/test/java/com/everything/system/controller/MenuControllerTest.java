package com.everything.system.controller;

import com.everything.system.entity.Menu;
import com.everything.system.service.MenuService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("MenuController 菜单管理控制器")
class MenuControllerTest {

    private MockMvc mockMvc;
    private MenuService menuService;

    @BeforeEach
    void setUp() {
        menuService = mock(MenuService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new MenuController(menuService)).build();
    }

    @Test
    @DisplayName("GET /system/menu/tree 返回菜单树")
    void tree_success() throws Exception {
        Map<String, Object> menu = new LinkedHashMap<>();
        menu.put("id", 1);
        menu.put("name", "系统管理");
        menu.put("children", Collections.emptyList());
        when(menuService.treeList()).thenReturn(List.of(menu));

        mockMvc.perform(get("/system/menu/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("系统管理"));
    }

    @Test
    @DisplayName("GET /system/menu/user 未登录时返回空列表")
    void userMenus_notLoggedIn_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/system/menu/user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    @DisplayName("GET /system/menu/{id} 根据ID查询菜单")
    void getById_success() throws Exception {
        Menu menu = new Menu();
        menu.setId(1L);
        menu.setName("用户管理");
        menu.setPath("/system/user");
        when(menuService.getById(1L)).thenReturn(menu);

        mockMvc.perform(get("/system/menu/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("用户管理"))
                .andExpect(jsonPath("$.data.path").value("/system/user"));
    }

    @Test
    @DisplayName("POST /system/menu 创建菜单成功")
    void create_success() throws Exception {
        doNothing().when(menuService).create(any());

        mockMvc.perform(post("/system/menu")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"新菜单\",\"path\":\"/system/new\",\"parentId\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));
    }

    @Test
    @DisplayName("PUT /system/menu 更新菜单成功")
    void update_success() throws Exception {
        doNothing().when(menuService).update(any());

        mockMvc.perform(put("/system/menu")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"name\":\"更新菜单\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));
    }

    @Test
    @DisplayName("DELETE /system/menu/{id} 删除菜单成功")
    void delete_success() throws Exception {
        doNothing().when(menuService).delete(1L);

        mockMvc.perform(delete("/system/menu/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    @DisplayName("GET /system/menu/role/{roleId} 获取角色菜单ID列表")
    void getMenuIdsByRoleId_success() throws Exception {
        when(menuService.getMenuIdsByRoleId(1L)).thenReturn(List.of(1L, 2L, 3L));

        mockMvc.perform(get("/system/menu/role/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(3));
    }
}
