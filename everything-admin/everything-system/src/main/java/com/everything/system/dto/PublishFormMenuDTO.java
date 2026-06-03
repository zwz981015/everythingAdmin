package com.everything.system.dto;

/**
 * 发布表单为菜单请求DTO
 */
public record PublishFormMenuDTO(
        Long parentId,
        String formKey,
        String formName,
        String icon,
        Integer sort,
        String menuMode
) {}
