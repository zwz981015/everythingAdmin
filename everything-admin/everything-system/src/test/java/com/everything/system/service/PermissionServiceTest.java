package com.everything.system.service;

import com.everything.common.security.LoginUser;
import com.everything.system.entity.Menu;
import com.everything.system.entity.RoleMenu;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.RoleMenuMapper;
import com.everything.system.service.impl.PermissionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * PermissionService 按钮权限测试
 *
 * TDD 流程:
 * 1. RED - 先写测试，验证测试失败
 * 2. GREEN - 实现代码让测试通过
 * 3. REFACTOR - 重构优化
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PermissionService 按钮权限服务测试")
class PermissionServiceTest {

    @Mock
    private MenuMapper menuMapper;

    @Mock
    private RoleMenuMapper roleMenuMapper;

    private PermissionServiceImpl permissionService;

    @BeforeEach
    void setUp() {
        permissionService = new PermissionServiceImpl(menuMapper, roleMenuMapper);
    }

    @Test
    @DisplayName("获取用户按钮权限 - 应返回用户所有角色的按钮权限码")
    void getUserButtonPermissions_success() {
        // Given
        Long userId = 1L;
        Set<Long> roleIds = Set.of(1L, 2L);

        // 模拟角色1的按钮权限
        Menu button1 = createMenu(10L, "user:add", "F");
        Menu button2 = createMenu(11L, "user:delete", "F");
        Menu button3 = createMenu(12L, "user:edit", "F");

        // 模拟角色2的按钮权限
        Menu button4 = createMenu(13L, "role:assign", "F");

        when(roleMenuMapper.selectList(any())).thenReturn(List.of(
                createRoleMenu(1L, 10L),
                createRoleMenu(1L, 11L),
                createRoleMenu(1L, 12L),
                createRoleMenu(2L, 13L)
        ));
        when(menuMapper.selectList(any(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.class))).thenReturn(List.of(button1, button2, button3, button4));

        // When
        Set<String> permissions = permissionService.getUserButtonPermissions(userId, roleIds);

        // Then
        assertThat(permissions).isNotNull();
        assertThat(permissions).containsExactlyInAnyOrder(
                "user:add", "user:delete", "user:edit", "role:assign"
        );
    }

    @Test
    @DisplayName("获取用户按钮权限 - 空角色返回空集合")
    void getUserButtonPermissions_emptyRoles() {
        // Given
        Long userId = 1L;
        Set<Long> roleIds = Collections.emptySet();

        // When
        Set<String> permissions = permissionService.getUserButtonPermissions(userId, roleIds);

        // Then
        assertThat(permissions).isEmpty();
    }

    @Test
    @DisplayName("获取用户按钮权限 - 无按钮权限时返回空集合")
    void getUserButtonPermissions_noButtonPermissions() {
        // Given
        Long userId = 1L;
        Set<Long> roleIds = Set.of(1L);

        // 只有菜单类型，没有按钮
        Menu menu1 = createMenu(1L, "system:user", "C");
        Menu menu2 = createMenu(2L, "system:role", "M");

        when(roleMenuMapper.selectList(any())).thenReturn(List.of(
                createRoleMenu(1L, 1L),
                createRoleMenu(1L, 2L)
        ));
        // 模拟SQL查询结果：类型C和M的菜单不是按钮，所以查询F类型返回空
        when(menuMapper.selectList(any(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        // When
        Set<String> permissions = permissionService.getUserButtonPermissions(userId, roleIds);

        // Then
        assertThat(permissions).isEmpty();
    }

    @Test
    @DisplayName("获取用户按钮权限 - 权限码去重")
    void getUserButtonPermissions_deduplication() {
        // Given
        Long userId = 1L;
        Set<Long> roleIds = Set.of(1L, 2L);

        // 两个角色都有相同的按钮权限
        Menu button1 = createMenu(10L, "user:view", "F");

        when(roleMenuMapper.selectList(any())).thenReturn(List.of(
                createRoleMenu(1L, 10L),
                createRoleMenu(2L, 10L)  // 同一按钮分配给两个角色
        ));
        when(menuMapper.selectList(any(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.class))).thenReturn(List.of(button1));

        // When
        Set<String> permissions = permissionService.getUserButtonPermissions(userId, roleIds);

        // Then
        assertThat(permissions).hasSize(1);
        assertThat(permissions).containsExactly("user:view");
    }

    // ============ Helper Methods ============

    private Menu createMenu(Long id, String code, String type) {
        Menu menu = new Menu();
        menu.setId(id);
        menu.setCode(code);
        menu.setType(type);
        menu.setName(code);
        return menu;
    }

    private RoleMenu createRoleMenu(Long roleId, Long menuId) {
        RoleMenu roleMenu = new RoleMenu();
        roleMenu.setRoleId(roleId);
        roleMenu.setMenuId(menuId);
        return roleMenu;
    }
}
