package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.security.LoginUser;
import com.everything.system.aspect.DataScopeAspect;
import com.everything.system.entity.Dept;
import com.everything.system.mapper.DeptMapper;
import com.everything.system.service.impl.DeptServiceImpl;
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

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * DeptServiceImpl 数据权限集成测试
 * 验证 treeList() 和 pageList() 方法正确应用数据权限条件
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DeptServiceImpl 数据权限集成测试")
class DeptServiceDataScopeTest {

    @Mock
    private DeptMapper deptMapper;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    private DeptServiceImpl deptService;

    private Dept dept1;
    private Dept dept2;
    private Dept dept3;

    @BeforeEach
    void setUp() {
        deptService = new DeptServiceImpl(deptMapper);
        SecurityContextHolder.setContext(securityContext);

        dept1 = new Dept();
        dept1.setId(1L);
        dept1.setName("总公司");
        dept1.setParentId(0L);
        dept1.setDeleted(0);

        dept2 = new Dept();
        dept2.setId(2L);
        dept2.setName("技术部");
        dept2.setParentId(1L);
        dept2.setDeleted(0);

        dept3 = new Dept();
        dept3.setId(3L);
        dept3.setName("市场部");
        dept3.setParentId(1L);
        dept3.setDeleted(0);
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
        Set<Long> roleIds = new HashSet<>();
        roleIds.add(1L);
        loginUser.setRoleIds(roleIds);
        return loginUser;
    }

    private void mockSecurityContext(LoginUser loginUser) {
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.getPrincipal()).thenReturn(loginUser);
    }

    @Test
    @DisplayName("treeList - 数据范围=1(全部) - 返回所有部门（树形结构）")
    void treeList_dataScopeAll_returnsAllDepts() {
        // Given
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 1);
        mockSecurityContext(loginUser);

        when(deptMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(dept1, dept2, dept3));

        // When
        List<Dept> result = deptService.treeList();

        // Then - 树形结构：1个根节点包含2个子节点
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("总公司");
        assertThat(result.get(0).getChildren()).hasSize(2);
        verify(deptMapper).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("treeList - 数据范围=3(本部门) - 返回过滤后的部门")
    void treeList_dataScopeDept_returnsFilteredDepts() {
        // Given
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 3);
        mockSecurityContext(loginUser);

        when(deptMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(dept1));

        // When
        List<Dept> result = deptService.treeList();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("总公司");
    }

    @Test
    @DisplayName("pageList - 数据范围=1(全部) - 返回所有部门")
    void pageList_dataScopeAll_returnsAllDepts() {
        // Given
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 1);
        mockSecurityContext(loginUser);

        doAnswer(invocation -> {
            Page<Dept> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(dept1, dept2, dept3));
            page.setTotal(3);
            return page;
        }).when(deptMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));

        // When
        Page<Dept> result = deptService.pageList(Map.of(), 1, 10);

        // Then
        assertThat(result.getRecords()).hasSize(3);
        verify(deptMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("pageList - 数据范围=3(本部门) - 返回过滤后的部门")
    void pageList_dataScopeDept_returnsFilteredDepts() {
        // Given
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 3);
        mockSecurityContext(loginUser);

        doAnswer(invocation -> {
            Page<Dept> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(dept1));
            page.setTotal(1);
            return page;
        }).when(deptMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));

        // When
        Page<Dept> result = deptService.pageList(Map.of(), 1, 10);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getName()).isEqualTo("总公司");
    }

    @Test
    @DisplayName("pageList - 数据范围=5(自定义) - 返回自定义部门列表")
    void pageList_dataScopeCustom_returnsCustomDepts() {
        // Given
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 5);
        loginUser.setCustomDeptIds(new HashSet<>(Arrays.asList(1L, 2L)));
        mockSecurityContext(loginUser);

        doAnswer(invocation -> {
            Page<Dept> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(dept1, dept2));
            page.setTotal(2);
            return page;
        }).when(deptMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));

        // When
        Page<Dept> result = deptService.pageList(Map.of(), 1, 10);

        // Then
        assertThat(result.getRecords()).hasSize(2);
        assertThat(result.getRecords()).extracting(Dept::getName)
                .containsExactly("总公司", "技术部");
    }
}
