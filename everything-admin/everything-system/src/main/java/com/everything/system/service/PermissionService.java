package com.everything.system.service;

import java.util.Set;

/**
 * 权限服务接口
 */
public interface PermissionService {

    /**
     * 获取用户的按钮权限列表
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 权限码集合，如 ["user:add", "user:delete", "role:assign"]
     */
    Set<String> getUserButtonPermissions(Long userId, Set<Long> roleIds);
}
