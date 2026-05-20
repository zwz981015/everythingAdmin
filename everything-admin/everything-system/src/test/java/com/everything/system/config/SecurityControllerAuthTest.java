package com.everything.system.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@DisplayName("控制器方法级权限测试")
class SecurityControllerAuthTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    @DisplayName("用户管理需要 system:user 权限")
    class UserControllerAuth {

        @Test
        @WithMockUser(authorities = "wrong:permission")
        @DisplayName("无 system:user 权限的用户访问PUT /system/user 应被拒绝(403)")
        void updateUser_withoutAuthority_shouldForbid() throws Exception {
            mockMvc.perform(put("/system/user")
                            .contentType("application/json")
                            .content("{\"id\":1,\"username\":\"test\"}"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(authorities = "wrong:permission")
        @DisplayName("无 system:user 权限的用户访问DELETE /system/user/1 应被拒绝(403)")
        void deleteUser_withoutAuthority_shouldForbid() throws Exception {
            mockMvc.perform(delete("/system/user/1"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("角色管理需要 system:role 权限")
    class RoleControllerAuth {

        @Test
        @WithMockUser(authorities = "wrong:permission")
        @DisplayName("无 system:role 权限的用户访问POST /system/role 应被拒绝(403)")
        void createRole_withoutAuthority_shouldForbid() throws Exception {
            mockMvc.perform(post("/system/role")
                            .contentType("application/json")
                            .content("{\"name\":\"test-role\"}"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(authorities = "wrong:permission")
        @DisplayName("无 system:role 权限的用户访问PUT /system/role 应被拒绝(403)")
        void updateRole_withoutAuthority_shouldForbid() throws Exception {
            mockMvc.perform(put("/system/role")
                            .contentType("application/json")
                            .content("{\"id\":1,\"name\":\"test\"}"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("菜单管理需要 system:menu 权限")
    class MenuControllerAuth {

        @Test
        @WithMockUser(authorities = "wrong:permission")
        @DisplayName("无 system:menu 权限的用户访问POST /system/menu 应被拒绝(403)")
        void createMenu_withoutAuthority_shouldForbid() throws Exception {
            mockMvc.perform(post("/system/menu")
                            .contentType("application/json")
                            .content("{\"name\":\"test-menu\"}"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(authorities = "wrong:permission")
        @DisplayName("无 system:menu 权限的用户访问PUT /system/menu 应被拒绝(403)")
        void updateMenu_withoutAuthority_shouldForbid() throws Exception {
            mockMvc.perform(put("/system/menu")
                            .contentType("application/json")
                            .content("{\"id\":1,\"name\":\"test\"}"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("部门管理需要 system:dept 权限")
    class DeptControllerAuth {

        @Test
        @WithMockUser(authorities = "wrong:permission")
        @DisplayName("无 system:dept 权限的用户访问POST /system/dept 应被拒绝(403)")
        void createDept_withoutAuthority_shouldForbid() throws Exception {
            mockMvc.perform(post("/system/dept")
                            .contentType("application/json")
                            .content("{\"name\":\"test-dept\"}"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("导出端点需要 system:export 权限")
    class ExportControllerAuth {

        @Test
        @WithMockUser(authorities = "wrong:permission")
        @DisplayName("无 system:export 权限的用户访问GET /system/user/export 应被拒绝(403)")
        void exportUsers_withoutAuthority_shouldForbid() throws Exception {
            mockMvc.perform(get("/system/user/export"))
                    .andExpect(status().isForbidden());
        }
    }
}
