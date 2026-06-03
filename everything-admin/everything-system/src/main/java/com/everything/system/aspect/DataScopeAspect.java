package com.everything.system.aspect;

import com.everything.common.annotation.DataScope;
import com.everything.common.security.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 数据权限切面
 * 根据用户角色的数据范围自动拼接SQL过滤条件
 *
 * 数据范围:
 *   1 = 全部数据（不过滤）
 *   2 = 仅本人数据（按 create_by 过滤）
 *   3 = 本部门数据（按 dept_id 过滤）
 *   4 = 本部门及以下数据（按 dept_id IN 子查询过滤）
 *   5 = 自定义部门数据（按 dept_id IN 自定义列表过滤）
 *
 * 使用方式:
 *   1. 在 Service 方法上添加 @DataScope(deptAlias = "d", userAlias = "u")
 *   2. 在查询构建后调用 DataScopeAspect.getDataScopeCondition() 获取条件
 *   3. 使用 wrapper.apply(condition) 应用条件
 */
@Slf4j
@Aspect
@Component
public class DataScopeAspect {

    public static final int DATA_SCOPE_ALL = 1;
    public static final int DATA_SCOPE_SELF = 2;
    public static final int DATA_SCOPE_DEPT = 3;
    public static final int DATA_SCOPE_DEPT_AND_CHILD = 4;
    public static final int DATA_SCOPE_CUSTOM = 5;

    /** ThreadLocal 存储数据权限 SQL 条件 */
    private static final ThreadLocal<String> DATA_SCOPE_CONDITION = new ThreadLocal<>();

    @Pointcut("@annotation(com.everything.common.annotation.DataScope)")
    public void dataScopePointcut() {}

    @Around("dataScopePointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        try {
            LoginUser loginUser = getLoginUser();
            if (loginUser == null) {
                return point.proceed();
            }

            MethodSignature signature = (MethodSignature) point.getSignature();
            Method method = signature.getMethod();
            DataScope annotation = method.getAnnotation(DataScope.class);
            if (annotation == null) {
                return point.proceed();
            }

            int dataScope = getDataScope(loginUser);
            if (dataScope != DATA_SCOPE_ALL) {
                String condition = buildCondition(annotation, loginUser, dataScope);
                DATA_SCOPE_CONDITION.set(condition);
                log.debug("数据权限条件已设置: {}", condition);
            }

            return point.proceed();
        } finally {
            DATA_SCOPE_CONDITION.remove();
        }
    }

    /**
     * 获取当前数据权限SQL条件
     * 供 Service 层调用以应用数据权限过滤
     *
     * @return SQL条件字符串，如 " AND u.dept_id = 1"，无条件时返回null
     */
    public static String getDataScopeCondition() {
        return DATA_SCOPE_CONDITION.get();
    }

    /**
     * 检查是否有数据权限条件需要应用
     */
    public static boolean hasDataScope() {
        String condition = DATA_SCOPE_CONDITION.get();
        return condition != null && !condition.isEmpty();
    }

    private LoginUser getLoginUser() {
        try {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
                return (LoginUser) authentication.getPrincipal();
            }
        } catch (Exception e) {
            log.debug("获取当前登录用户失败", e);
        }
        return null;
    }

    private int getDataScope(LoginUser loginUser) {
        return loginUser.getDataScope() != null ? loginUser.getDataScope() : DATA_SCOPE_ALL;
    }

    /**
     * 构建数据权限SQL条件
     *
     * @param annotation 数据权限注解
     * @param loginUser 当前登录用户
     * @param dataScope 数据范围类型
     * @return SQL条件字符串，如 " AND u.dept_id = 1"
     */
    private String buildCondition(DataScope annotation, LoginUser loginUser, int dataScope) {
        String deptColumn = buildColumn(annotation.deptAlias(), "dept_id");
        String userColumn = buildColumn(annotation.userAlias(), "create_by");

        return switch (dataScope) {
            case DATA_SCOPE_SELF ->
                String.format(" AND %s = '%s'", userColumn, escapeSql(loginUser.getUsername()));
            case DATA_SCOPE_DEPT ->
                String.format(" AND %s = %d", deptColumn, loginUser.getDeptId());
            case DATA_SCOPE_DEPT_AND_CHILD ->
                String.format(" AND %s IN (SELECT id FROM sys_dept WHERE id = %d OR FIND_IN_SET(%d, ancestors))",
                        deptColumn, loginUser.getDeptId(), loginUser.getDeptId());
            case DATA_SCOPE_CUSTOM -> {
                Set<Long> customDeptIds = loginUser.getCustomDeptIds();
                if (customDeptIds == null || customDeptIds.isEmpty()) {
                    yield " AND 1 = 0";
                }
                String ids = customDeptIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                yield String.format(" AND %s IN (%s)", deptColumn, ids);
            }
            default -> "";
        };
    }

    private String buildColumn(String alias, String column) {
        if (alias == null || alias.isEmpty()) {
            return column;
        }
        return alias + "." + column;
    }

    private String escapeSql(String value) {
        return value == null ? "" : value.replace("'", "''");
    }
}
