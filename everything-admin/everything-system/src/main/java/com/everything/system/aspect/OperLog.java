package com.everything.system.aspect;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 标注在需要记录操作日志的方法上
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {
    /**
     * 操作描述
     */
    String value();
}
