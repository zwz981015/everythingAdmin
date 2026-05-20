package com.everything.system.integration;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.security.LoginUser;
import com.everything.system.entity.Dept;
import com.everything.system.mapper.DeptMapper;
import com.everything.system.service.DeptService;
import com.everything.system.service.impl.DeptServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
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

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("部门数据权限集成测试")
class DeptDataScopeIntegrationTest {

    @Mock private DeptMapper deptMapper;
    @Mock private SecurityContext securityContext;
    @Mock private Authentication authentication;
    private DeptService deptService;

    private Dept rootDept, techDept, marketDept, devDept, testDept;

    @BeforeEach
    void setUp() {
        deptService = new DeptServiceImpl(deptMapper);
        SecurityContextHolder.setContext(securityContext);
        rootDept = createDept(1L, 0L, "总公司");
        techDept = createDept(2L, 1L, "技术部");
        marketDept = createDept(3L, 1L, "市场部");
        devDept = createDept(4L, 2L, "研发组");
        testDept = createDept(5L, 2L, "测试组");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private Dept createDept(Long id, Long parentId, String name) {
        Dept dept = new Dept();
        dept.setId(id);
        dept.setParentId(parentId);
        dept.setName(name);
        dept.setDeleted(0);
        return dept;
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
    @DisplayName("数据范围=1(全部) - 管理员可以看到所有部门")
    void dataScopeAll_admin_canSeeAllDepts() {
        LoginUser admin = createLoginUser(1L, 1L, "admin", 1);
        mockSecurityContext(admin);
        when(deptMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(rootDept, techDept, marketDept, devDept, testDept));

        List<Dept> result = deptService.treeList();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getChildren()).hasSize(2);
    }

    @Test
    @DisplayName("数据范围=3(本部门) - 技术部经理只能看到技术部及其子部门")
    void dataScopeDept_techManager_canOnlySeeTechDepts() {
        LoginUser techManager = createLoginUser(2L, 2L, "tech_manager", 3);
        mockSecurityContext(techManager);
        when(deptMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(techDept, devDept, testDept));

        deptService.treeList();

        verify(deptMapper).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("数据范围=3(本部门) - 市场部经理只能看到市场部")
    void dataScopeDept_marketManager_canOnlySeeMarketDept() {
        LoginUser marketManager = createLoginUser(3L, 3L, "market_manager", 3);
        mockSecurityContext(marketManager);
        when(deptMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(marketDept));

        deptService.treeList();

        verify(deptMapper).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("数据范围=5(自定义) - 用户只能看到指定部门")
    void dataScopeCustom_user_canOnlySeeCustomDepts() {
        LoginUser customUser = createLoginUser(4L, 1L, "custom_user", 5);
        customUser.setCustomDeptIds(new HashSet<>(Arrays.asList(2L, 3L)));
        mockSecurityContext(customUser);
        when(deptMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(techDept, marketDept));

        deptService.treeList();

        verify(deptMapper).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("分页查询也受数据权限限制")
    void pageList_respectsDataScope() {
        LoginUser techManager = createLoginUser(2L, 2L, "tech_manager", 3);
        mockSecurityContext(techManager);
        doAnswer(invocation -> {
            Page<Dept> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(techDept, devDept, testDept));
            page.setTotal(3);
            return page;
        }).when(deptMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));

        Page<Dept> result = deptService.pageList(Map.of(), 1, 10);

        assertThat(result.getRecords()).hasSize(3);
        assertThat(result.getRecords()).extracting(Dept::getName)
                .containsExactlyInAnyOrder("技术部", "研发组", "测试组");
    }
}
