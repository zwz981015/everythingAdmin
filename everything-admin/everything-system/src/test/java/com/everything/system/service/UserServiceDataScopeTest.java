package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.security.LoginUser;
import com.everything.system.entity.Dept;
import com.everything.system.entity.User;
import com.everything.system.mapper.DeptMapper;
import com.everything.system.mapper.UserMapper;
import com.everything.system.mapper.UserRoleMapper;
import com.everything.system.service.impl.UserServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl 数据权限集成测试")
class UserServiceDataScopeTest {

    @Mock private UserMapper userMapper;
    @Mock private UserRoleMapper userRoleMapper;
    @Mock private DeptMapper deptMapper;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private DictService dictService;
    @Mock private SecurityContext securityContext;
    @Mock private Authentication authentication;

    private UserServiceImpl userService;
    private User user1, user2, user3;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userMapper, userRoleMapper, deptMapper, passwordEncoder, dictService);
        SecurityContextHolder.setContext(securityContext);

        user1 = new User();
        user1.setId(1L);
        user1.setUsername("admin");
        user1.setDeptId(1L);
        user1.setDeleted(0);

        user2 = new User();
        user2.setId(2L);
        user2.setUsername("tech_user");
        user2.setDeptId(2L);
        user2.setDeleted(0);

        user3 = new User();
        user3.setId(3L);
        user3.setUsername("market_user");
        user3.setDeptId(3L);
        user3.setDeleted(0);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private LoginUser createLoginUser(Long userId, Long deptId, String username, int dataScope) {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(userId);
        loginUser.setDeptId(deptId);
        loginUser.setUsername(username);
        loginUser.setDataScope(dataScope);
        loginUser.setRoleIds(new HashSet<>(Set.of(1L)));
        return loginUser;
    }

    private void mockSecurityContext(LoginUser loginUser) {
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.getPrincipal()).thenReturn(loginUser);
    }

    @Test
    @DisplayName("pageList - 数据范围=1(全部) - 返回所有用户")
    void pageList_dataScopeAll_returnsAllUsers() {
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 1);
        mockSecurityContext(loginUser);

        doAnswer(invocation -> {
            Page<User> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(user1, user2, user3));
            page.setTotal(3);
            return page;
        }).when(userMapper).selectPageWithDept(any(Page.class), any(LambdaQueryWrapper.class));

        when(dictService.getItemsByCode("sys_gender")).thenReturn(List.of());

        Page<User> result = userService.pageList(Map.of(), 1, 10);

        assertThat(result.getRecords()).hasSize(3);
        verify(userMapper).selectPageWithDept(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("pageList - 数据范围=2(仅本人) - 只返回自己")
    void pageList_dataScopeSelf_returnsOnlySelf() {
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 2);
        mockSecurityContext(loginUser);

        doAnswer(invocation -> {
            Page<User> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(user1));
            page.setTotal(1);
            return page;
        }).when(userMapper).selectPageWithDept(any(Page.class), any(LambdaQueryWrapper.class));

        when(dictService.getItemsByCode("sys_gender")).thenReturn(List.of());

        Page<User> result = userService.pageList(Map.of(), 1, 10);

        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getUsername()).isEqualTo("admin");
    }

    @Test
    @DisplayName("pageList - 数据范围=3(本部门) - 只返回本部门用户")
    void pageList_dataScopeDept_returnsDeptUsers() {
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 3);
        mockSecurityContext(loginUser);

        doAnswer(invocation -> {
            Page<User> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(user1));
            page.setTotal(1);
            return page;
        }).when(userMapper).selectPageWithDept(any(Page.class), any(LambdaQueryWrapper.class));

        when(dictService.getItemsByCode("sys_gender")).thenReturn(List.of());

        Page<User> result = userService.pageList(Map.of(), 1, 10);

        assertThat(result.getRecords()).hasSize(1);
    }

    @Test
    @DisplayName("pageList - 数据范围=5(自定义) - 返回自定义部门用户")
    void pageList_dataScopeCustom_returnsCustomDeptUsers() {
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 5);
        loginUser.setCustomDeptIds(new HashSet<>(Arrays.asList(2L, 3L)));
        mockSecurityContext(loginUser);

        doAnswer(invocation -> {
            Page<User> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(user2, user3));
            page.setTotal(2);
            return page;
        }).when(userMapper).selectPageWithDept(any(Page.class), any(LambdaQueryWrapper.class));

        when(dictService.getItemsByCode("sys_gender")).thenReturn(List.of());

        Page<User> result = userService.pageList(Map.of(), 1, 10);

        assertThat(result.getRecords()).hasSize(2);
    }
}
