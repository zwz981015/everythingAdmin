package com.everything.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.User;
import com.everything.system.service.UserService;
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

@DisplayName("UserController 用户管理控制器")
class UserControllerTest {

    private MockMvc mockMvc;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService)).build();
    }

    @Test
    @DisplayName("GET /system/user/page 分页查询返回用户列表")
    void page_success() throws Exception {
        Page<User> page = new Page<>(1, 10);
        when(userService.pageList(anyMap(), eq(1), eq(10))).thenReturn(page);

        mockMvc.perform(get("/system/user/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /system/user/{id} 根据ID查询用户，不返回密码")
    void getById_success() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setNickname("管理员");
        when(userService.getById(1L)).thenReturn(user);

        mockMvc.perform(get("/system/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    @DisplayName("POST /system/user 创建用户成功")
    void create_success() throws Exception {
        doNothing().when(userService).create(any());

        mockMvc.perform(post("/system/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newuser\",\"password\":\"Pass123!\",\"nickname\":\"新用户\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));
    }

    @Test
    @DisplayName("PUT /system/user 更新用户成功")
    void update_success() throws Exception {
        doNothing().when(userService).update(any());

        mockMvc.perform(put("/system/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nickname\":\"更新昵称\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));
    }

    @Test
    @DisplayName("DELETE /system/user/{id} 删除用户成功")
    void delete_success() throws Exception {
        doNothing().when(userService).delete(1L);

        mockMvc.perform(delete("/system/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    @DisplayName("PUT /system/user/{id}/roles 分配角色成功")
    void assignRoles_success() throws Exception {
        doNothing().when(userService).assignRoles(eq(1L), anyList());

        mockMvc.perform(put("/system/user/1/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1,2,3]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("角色分配成功"));
    }

    @Test
    @DisplayName("GET /system/user/{id}/roles 获取用户角色ID列表")
    void getRoleIds_success() throws Exception {
        when(userService.getRoleIds(1L)).thenReturn(List.of(1L, 2L));

        mockMvc.perform(get("/system/user/1/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0]").value(1))
                .andExpect(jsonPath("$.data[1]").value(2));
    }

    @Test
    @DisplayName("PUT /system/user/{id}/password 重置密码成功并返回新密码")
    void resetPassword_success() throws Exception {
        when(userService.resetPassword(1L)).thenReturn("NewPass123!");

        mockMvc.perform(put("/system/user/1/password"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("密码重置成功，新密码已生成"))
                .andExpect(jsonPath("$.data").value("NewPass123!"));
    }

    @Test
    @DisplayName("PUT /system/user/{id}/status 切换用户状态成功")
    void toggleStatus_success() throws Exception {
        doNothing().when(userService).toggleStatus(1L, 0);

        mockMvc.perform(put("/system/user/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("状态切换成功"));
    }

    @Test
    @DisplayName("DELETE /system/user/batch 批量删除用户成功")
    void batchDelete_success() throws Exception {
        doNothing().when(userService).batchDelete(anyList());

        mockMvc.perform(delete("/system/user/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1,2,3]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("批量删除成功"));
    }
}
