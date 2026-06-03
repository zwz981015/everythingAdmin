package com.everything.common.annotation;

import java.lang.annotation.*;

/**
 * 数据权限注解
 * 标注在需要数据权限过滤的方法上
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {

    /**
     * 部门表的别名
     * 用于SQL拼接: AND {deptAlias}.dept_id IN (...)
     */
    String deptAlias() default "";

    /**
     * 用户表的别名
     * 用于SQL拼接: AND {userAlias}.create_by = #{currentUser.username}
     */
    String userAlias() default "";

    /**
     * 数据范围类型字段名
     * 默认为角色表的 data_scope 字段
     */
    String scopeColumn() default "data_scope";
}
