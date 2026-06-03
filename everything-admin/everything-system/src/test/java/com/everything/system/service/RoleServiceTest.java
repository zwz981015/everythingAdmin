package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.Role;
import com.everything.system.entity.RoleMenu;
import com.everything.system.mapper.RoleMapper;
import com.everything.system.mapper.RoleMenuMapper;
import com.everything.system.service.impl.RoleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoleService 角色服务测试")
class RoleServiceTest {

    @Mock
    private RoleMapper roleMapper;

    @Mock
    private RoleMenuMapper roleMenuMapper;

    private RoleServiceImpl roleService;

    @BeforeEach
    void setUp() {
        roleService = new RoleServiceImpl(roleMapper, roleMenuMapper);
    }

    private Role createTestRole(Long id, String name, String code) {
        Role role = new Role();
        role.setId(id);
        role.setName(name);
        role.setCode(code);
        role.setStatus(1);
        role.setDeleted(0);
        return role;
    }

    // ==================== pageList ====================

    @Nested
    @DisplayName("分页查询")
    class PageListTests {

        @Test
        @DisplayName("无查询条件时返回分页结果")
        void pageList_noQuery_shouldReturnPage() {
            Page<Role> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(roleMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Page<Role> result = roleService.pageList(null, 1, 10);

            assertThat(result).isNotNull();
            assertThat(result.getRecords()).isEmpty();
            verify(roleMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("按名称模糊查询")
        void pageList_withNameFilter_shouldApplyLikeQuery() {
            Page<Role> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(roleMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Map<String, Object> query = new HashMap<>();
            query.put("name", "admin");
            roleService.pageList(query, 1, 10);

            verify(roleMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("按状态精确查询")
        void pageList_withStatusFilter_shouldApplyEqQuery() {
            Page<Role> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(roleMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Map<String, Object> query = new HashMap<>();
            query.put("status", "1");
            roleService.pageList(query, 1, 10);

            verify(roleMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("按编码精确查询")
        void pageList_withCodeFilter_shouldApplyEqQuery() {
            Page<Role> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(roleMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Map<String, Object> query = new HashMap<>();
            query.put("code", "admin");
            roleService.pageList(query, 1, 10);

            verify(roleMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }
    }

    // ==================== getById ====================

    @Nested
    @DisplayName("根据ID查询")
    class GetByIdTests {

        @Test
        @DisplayName("角色存在时返回角色")
        void getById_existingRole_shouldReturnRole() {
            Role role = createTestRole(1L, "管理员", "admin");
            when(roleMapper.selectById(1L)).thenReturn(role);

            Role result = roleService.getById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("管理员");
            assertThat(result.getCode()).isEqualTo("admin");
        }

        @Test
        @DisplayName("角色不存在时抛出异常")
        void getById_nonExistingRole_shouldThrowException() {
            when(roleMapper.selectById(999L)).thenReturn(null);

            assertThatThrownBy(() -> roleService.getById(999L))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("角色不存在");
        }
    }

    // ==================== create ====================

    @Nested
    @DisplayName("创建角色")
    class CreateTests {

        @Test
        @DisplayName("正常创建角色")
        void create_validRole_shouldInsert() {
            Role role = createTestRole(null, "新角色", "new_role");
            when(roleMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
            when(roleMapper.insert(any(Role.class))).thenReturn(1);

            roleService.create(role);

            verify(roleMapper).insert(role);
        }

        @Test
        @DisplayName("角色编码已存在时抛出异常")
        void create_duplicateCode_shouldThrowException() {
            Role role = createTestRole(null, "新角色", "admin");
            Role existing = createTestRole(1L, "管理员", "admin");
            when(roleMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existing);

            assertThatThrownBy(() -> roleService.create(role))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("角色编码已存在");

            verify(roleMapper, never()).insert(any());
        }

        @Test
        @DisplayName("编码为空时不检查唯一性")
        void create_nullCode_shouldSkipUniquenessCheck() {
            Role role = createTestRole(null, "新角色", null);
            when(roleMapper.insert(any(Role.class))).thenReturn(1);

            roleService.create(role);

            verify(roleMapper, never()).selectOne(any(LambdaQueryWrapper.class));
            verify(roleMapper).insert(role);
        }
    }

    // ==================== update ====================

    @Nested
    @DisplayName("更新角色")
    class UpdateTests {

        @Test
        @DisplayName("正常更新角色")
        void update_existingRole_shouldUpdate() {
            Role role = createTestRole(1L, "更新后", "admin");
            Role existing = createTestRole(1L, "管理员", "admin");
            when(roleMapper.selectById(1L)).thenReturn(existing);
            when(roleMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
            when(roleMapper.updateById(any(Role.class))).thenReturn(1);

            roleService.update(role);

            verify(roleMapper).updateById(role);
        }

        @Test
        @DisplayName("角色不存在时抛出异常")
        void update_nonExistingRole_shouldThrowException() {
            Role role = createTestRole(999L, "不存在", "none");
            when(roleMapper.selectById(999L)).thenReturn(null);

            assertThatThrownBy(() -> roleService.update(role))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("角色不存在");
        }

        @Test
        @DisplayName("更新为重复编码时抛出异常")
        void update_duplicateCode_shouldThrowException() {
            Role role = createTestRole(1L, "更新后", "other_code");
            Role existing = createTestRole(1L, "管理员", "admin");
            Role duplicate = createTestRole(2L, "其他", "other_code");
            when(roleMapper.selectById(1L)).thenReturn(existing);
            when(roleMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(duplicate);

            assertThatThrownBy(() -> roleService.update(role))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("角色编码已存在");

            verify(roleMapper, never()).updateById(any());
        }
    }

    // ==================== delete ====================

    @Nested
    @DisplayName("删除角色")
    class DeleteTests {

        @Test
        @DisplayName("正常删除角色及菜单关联")
        void delete_existingRole_shouldDeleteRoleAndMenus() {
            Role role = createTestRole(1L, "管理员", "admin");
            when(roleMapper.selectById(1L)).thenReturn(role);
            when(roleMenuMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(0);
            when(roleMapper.deleteById(1L)).thenReturn(1);

            roleService.delete(1L);

            verify(roleMenuMapper).delete(any(LambdaQueryWrapper.class));
            verify(roleMapper).deleteById(1L);
        }

        @Test
        @DisplayName("角色不存在时抛出异常")
        void delete_nonExistingRole_shouldThrowException() {
            when(roleMapper.selectById(999L)).thenReturn(null);

            assertThatThrownBy(() -> roleService.delete(999L))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("角色不存在");
        }
    }

    // ==================== assignMenus ====================

    @Nested
    @DisplayName("分配菜单权限")
    class AssignMenusTests {

        @Test
        @DisplayName("正常分配菜单")
        void assignMenus_validRole_shouldReplaceMenus() {
            Role role = createTestRole(1L, "管理员", "admin");
            when(roleMapper.selectById(1L)).thenReturn(role);
            when(roleMenuMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(0);
            when(roleMenuMapper.insert(any(RoleMenu.class))).thenReturn(1);

            List<Long> menuIds = Arrays.asList(1L, 2L, 3L);
            roleService.assignMenus(1L, menuIds);

            verify(roleMenuMapper).delete(any(LambdaQueryWrapper.class));
            verify(roleMenuMapper, times(3)).insert(any(RoleMenu.class));
        }

        @Test
        @DisplayName("传入空菜单列表时只删除原有关联")
        void assignMenus_emptyMenuIds_shouldOnlyDelete() {
            Role role = createTestRole(1L, "管理员", "admin");
            when(roleMapper.selectById(1L)).thenReturn(role);
            when(roleMenuMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(2);

            roleService.assignMenus(1L, Collections.emptyList());

            verify(roleMenuMapper).delete(any(LambdaQueryWrapper.class));
            verify(roleMenuMapper, never()).insert(any(RoleMenu.class));
        }

        @Test
        @DisplayName("传入null菜单列表时只删除原有关联")
        void assignMenus_nullMenuIds_shouldOnlyDelete() {
            Role role = createTestRole(1L, "管理员", "admin");
            when(roleMapper.selectById(1L)).thenReturn(role);
            when(roleMenuMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(2);

            roleService.assignMenus(1L, null);

            verify(roleMenuMapper).delete(any(LambdaQueryWrapper.class));
            verify(roleMenuMapper, never()).insert(any(RoleMenu.class));
        }

        @Test
        @DisplayName("角色不存在时抛出异常")
        void assignMenus_nonExistingRole_shouldThrowException() {
            when(roleMapper.selectById(999L)).thenReturn(null);

            assertThatThrownBy(() -> roleService.assignMenus(999L, Arrays.asList(1L)))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("角色不存在");
        }
    }

    // ==================== getMenuIds ====================

    @Nested
    @DisplayName("获取角色菜单ID")
    class GetMenuIdsTests {

        @Test
        @DisplayName("返回角色关联的菜单ID列表")
        void getMenuIds_withMenus_shouldReturnMenuIds() {
            RoleMenu rm1 = new RoleMenu();
            rm1.setRoleId(1L);
            rm1.setMenuId(10L);
            RoleMenu rm2 = new RoleMenu();
            rm2.setRoleId(1L);
            rm2.setMenuId(20L);
            when(roleMenuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(Arrays.asList(rm1, rm2));

            List<Long> result = roleService.getMenuIds(1L);

            assertThat(result).containsExactly(10L, 20L);
        }

        @Test
        @DisplayName("无菜单关联时返回空列表")
        void getMenuIds_noMenus_shouldReturnEmptyList() {
            when(roleMenuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(Collections.emptyList());

            List<Long> result = roleService.getMenuIds(1L);

            assertThat(result).isEmpty();
        }
    }

    // ==================== toggleStatus ====================

    @Nested
    @DisplayName("切换角色状态")
    class ToggleStatusTests {

        @Test
        @DisplayName("启用角色")
        void toggleStatus_enable_shouldSetStatusTo1() {
            Role role = createTestRole(1L, "管理员", "admin");
            role.setStatus(0);
            when(roleMapper.selectById(1L)).thenReturn(role);
            when(roleMapper.updateById(any(Role.class))).thenReturn(1);

            roleService.toggleStatus(1L, 1);

            assertThat(role.getStatus()).isEqualTo(1);
            verify(roleMapper).updateById(role);
        }

        @Test
        @DisplayName("禁用角色")
        void toggleStatus_disable_shouldSetStatusTo0() {
            Role role = createTestRole(1L, "管理员", "admin");
            role.setStatus(1);
            when(roleMapper.selectById(1L)).thenReturn(role);
            when(roleMapper.updateById(any(Role.class))).thenReturn(1);

            roleService.toggleStatus(1L, 0);

            assertThat(role.getStatus()).isEqualTo(0);
            verify(roleMapper).updateById(role);
        }

        @Test
        @DisplayName("角色不存在时抛出异常")
        void toggleStatus_nonExistingRole_shouldThrowException() {
            when(roleMapper.selectById(999L)).thenReturn(null);

            assertThatThrownBy(() -> roleService.toggleStatus(999L, 1))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("角色不存在");
        }

        @Test
        @DisplayName("状态值无效时抛出异常")
        void toggleStatus_invalidStatus_shouldThrowException() {
            Role role = createTestRole(1L, "管理员", "admin");
            when(roleMapper.selectById(1L)).thenReturn(role);

            assertThatThrownBy(() -> roleService.toggleStatus(1L, 2))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("状态值无效");

            assertThatThrownBy(() -> roleService.toggleStatus(1L, -1))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("状态值无效");
        }
    }

    // ==================== batchDelete ====================

    @Nested
    @DisplayName("批量删除")
    class BatchDeleteTests {

        @Test
        @DisplayName("正常批量删除")
        void batchDelete_validIds_shouldDeleteAll() {
            List<Long> ids = Arrays.asList(1L, 2L, 3L);
            when(roleMapper.deleteBatchIds(ids)).thenReturn(3);
            when(roleMenuMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(0);

            roleService.batchDelete(ids);

            verify(roleMapper).deleteBatchIds(ids);
            verify(roleMenuMapper).delete(any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("空列表时抛出异常")
        void batchDelete_emptyList_shouldThrowException() {
            assertThatThrownBy(() -> roleService.batchDelete(Collections.emptyList()))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("请选择要删除的角色");
        }

        @Test
        @DisplayName("null列表时抛出异常")
        void batchDelete_nullList_shouldThrowException() {
            assertThatThrownBy(() -> roleService.batchDelete(null))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("请选择要删除的角色");
        }
    }
}
