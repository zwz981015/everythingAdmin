package com.everything.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.Role;
import com.everything.system.service.RoleService;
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

@DisplayName("RoleController 角色管理控制器")
class RoleControllerTest {

    private MockMvc mockMvc;
    private RoleService roleService;

    @BeforeEach
    void setUp() {
        roleService = mock(RoleService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new RoleController(roleService)).build();
    }

    @Test
    @DisplayName("GET /system/role/page 分页查询返回角色列表")
    void page_success() throws Exception {
        Page<Role> page = new Page<>(1, 10);
        when(roleService.pageList(anyMap(), eq(1), eq(10))).thenReturn(page);

        mockMvc.perform(get("/system/role/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /system/role/{id} 根据ID查询角色成功")
    void getById_success() throws Exception {
        Role role = new Role();
        role.setId(1L);
        role.setName("管理员");
        role.setCode("admin");
        when(roleService.getById(1L)).thenReturn(role);

        mockMvc.perform(get("/system/role/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("管理员"))
                .andExpect(jsonPath("$.data.code").value("admin"));
    }

    @Test
    @DisplayName("POST /system/role 创建角色成功")
    void create_success() throws Exception {
        doNothing().when(roleService).create(any());

        mockMvc.perform(post("/system/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"测试角色\",\"code\":\"test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));
    }

    @Test
    @DisplayName("PUT /system/role 更新角色成功")
    void update_success() throws Exception {
        doNothing().when(roleService).update(any());

        mockMvc.perform(put("/system/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"name\":\"更新角色\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));
    }

    @Test
    @DisplayName("DELETE /system/role/{id} 删除角色成功")
    void delete_success() throws Exception {
        doNothing().when(roleService).delete(1L);

        mockMvc.perform(delete("/system/role/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    @DisplayName("GET /system/role/{id}/menus 获取角色菜单ID列表")
    void getMenuIds_success() throws Exception {
        when(roleService.getMenuIds(1L)).thenReturn(List.of(1L, 2L, 3L));

        mockMvc.perform(get("/system/role/1/menus"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(3));
    }

    @Test
    @DisplayName("PUT /system/role/{id}/menus 分配菜单权限成功")
    void assignMenus_success() throws Exception {
        doNothing().when(roleService).assignMenus(eq(1L), anyList());

        mockMvc.perform(put("/system/role/1/menus")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1,2,3]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("权限分配成功"));
    }

    @Test
    @DisplayName("PUT /system/role/{id}/status 切换角色状态成功")
    void toggleStatus_success() throws Exception {
        doNothing().when(roleService).toggleStatus(1L, 0);

        mockMvc.perform(put("/system/role/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("状态切换成功"));
    }

    @Test
    @DisplayName("DELETE /system/role/batch 批量删除角色成功")
    void batchDelete_success() throws Exception {
        doNothing().when(roleService).batchDelete(anyList());

        mockMvc.perform(delete("/system/role/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1,2]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("批量删除成功"));
    }
}
