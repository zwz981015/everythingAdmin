package com.everything.common.enums;

/**
 * 业务操作类型枚举
 */
public enum BusinessType {
    OTHER("其他"),
    INSERT("新增"),
    UPDATE("修改"),
    DELETE("删除"),
    GRANT("授权"),
    EXPORT("导出"),
    IMPORT("导入"),
    QUERY("查询"),
    LOGIN("登录");

    private final String description;

    BusinessType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
