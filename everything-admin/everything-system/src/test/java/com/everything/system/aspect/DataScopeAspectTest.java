package com.everything.system.aspect;

import com.everything.common.annotation.DataScope;
import com.everything.common.security.LoginUser;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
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

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DataScopeAspect 数据权限切面测试")
class DataScopeAspectTest {

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    private DataScopeAspect dataScopeAspect;
    private Method annotatedMethod;

    @BeforeEach
    void setUp() throws Exception {
        dataScopeAspect = new DataScopeAspect();
        SecurityContextHolder.setContext(securityContext);
        annotatedMethod = TestService.class.getMethod("findUsers");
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

    private void mockJoinPoint() {
        lenient().when(joinPoint.getSignature()).thenReturn(methodSignature);
        lenient().when(methodSignature.getMethod()).thenReturn(annotatedMethod);
    }

    @Test
    @DisplayName("数据范围=1(全部) - 不设置ThreadLocal条件")
    void dataScope_all_noConditionSet() throws Throwable {
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 1);
        mockSecurityContext(loginUser);
        mockJoinPoint();

        String originalResult = "SELECT * FROM sys_user WHERE status = 1";
        when(joinPoint.proceed()).thenReturn(originalResult);

        Object result = dataScopeAspect.around(joinPoint);

        assertThat(result).isEqualTo(originalResult);
        assertThat(DataScopeAspect.getDataScopeCondition()).isNull();
    }

    @Test
    @DisplayName("数据范围=2(仅本人) - ThreadLocal存储create_by条件")
    void dataScope_self_setsCreateByCondition() throws Throwable {
        LoginUser loginUser = createLoginUser(1L, 1L, "admin", 2);
        mockSecurityContext(loginUser);
        mockJoinPoint();

        when(joinPoint.proceed()).thenAnswer(invocation -> {
            String condition = DataScopeAspect.getDataScopeCondition();
            assertThat(condition).containsIgnoringCase("create_by");
            assertThat(condition).contains("admin");
            return "result";
        });

        dataScopeAspect.around(joinPoint);
    }

    @Test
    @DisplayName("数据范围=3(本部门) - ThreadLocal存储dept_id条件")
    void dataScope_dept_setsDeptIdCondition() throws Throwable {
        LoginUser loginUser = createLoginUser(1L, 100L, "admin", 3);
        mockSecurityContext(loginUser);
        mockJoinPoint();

        when(joinPoint.proceed()).thenAnswer(invocation -> {
            String condition = DataScopeAspect.getDataScopeCondition();
            assertThat(condition).containsIgnoringCase("dept_id");
            assertThat(condition).contains("100");
            return "result";
        });

        dataScopeAspect.around(joinPoint);
    }

    @Test
    @DisplayName("数据范围=4(本部门及以下) - ThreadLocal存储dept_id IN条件")
    void dataScope_deptAndChild_setsDeptIdInCondition() throws Throwable {
        LoginUser loginUser = createLoginUser(1L, 100L, "admin", 4);
        mockSecurityContext(loginUser);
        mockJoinPoint();

        when(joinPoint.proceed()).thenAnswer(invocation -> {
            String condition = DataScopeAspect.getDataScopeCondition();
            assertThat(condition).containsIgnoringCase("dept_id");
            assertThat(condition).containsIgnoringCase("IN");
            return "result";
        });

        dataScopeAspect.around(joinPoint);
    }

    @Test
    @DisplayName("数据范围=5(自定义) - ThreadLocal存储自定义部门列表条件")
    void dataScope_custom_setsCustomDeptCondition() throws Throwable {
        LoginUser loginUser = createLoginUser(1L, 100L, "admin", 5);
        loginUser.setCustomDeptIds(new HashSet<>(Arrays.asList(100L, 200L, 300L)));
        mockSecurityContext(loginUser);
        mockJoinPoint();

        when(joinPoint.proceed()).thenAnswer(invocation -> {
            String condition = DataScopeAspect.getDataScopeCondition();
            assertThat(condition).containsIgnoringCase("dept_id");
            assertThat(condition).containsIgnoringCase("IN");
            assertThat(condition).contains("200");
            return "result";
        });

        dataScopeAspect.around(joinPoint);
    }

    @Test
    @DisplayName("未登录用户 - 不设置条件")
    void dataScope_noLoginUser_noConditionSet() throws Throwable {
        when(securityContext.getAuthentication()).thenReturn(null);
        mockJoinPoint();

        String originalResult = "some result";
        when(joinPoint.proceed()).thenReturn(originalResult);

        Object result = dataScopeAspect.around(joinPoint);

        assertThat(result).isEqualTo(originalResult);
        assertThat(DataScopeAspect.getDataScopeCondition()).isNull();
    }

    @Test
    @DisplayName("around方法执行后清除ThreadLocal")
    void dataScope_threadLocalClearedAfterExecution() throws Throwable {
        LoginUser loginUser = createLoginUser(1L, 100L, "admin", 3);
        mockSecurityContext(loginUser);
        mockJoinPoint();

        when(joinPoint.proceed()).thenReturn("result");

        dataScopeAspect.around(joinPoint);

        assertThat(DataScopeAspect.getDataScopeCondition()).isNull();
        assertThat(DataScopeAspect.hasDataScope()).isFalse();
    }

    @Test
    @DisplayName("hasDataScope - 有条件时返回true")
    void hasDataScope_whenConditionSet_returnsTrue() throws Throwable {
        LoginUser loginUser = createLoginUser(1L, 100L, "admin", 3);
        mockSecurityContext(loginUser);
        mockJoinPoint();

        when(joinPoint.proceed()).thenAnswer(invocation -> {
            assertThat(DataScopeAspect.hasDataScope()).isTrue();
            return "result";
        });

        dataScopeAspect.around(joinPoint);
    }

    /** Test service with @DataScope annotated method */
    static class TestService {
        @DataScope(deptAlias = "d", userAlias = "u")
        public String findUsers() { return ""; }
    }
}
