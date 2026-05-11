package com.everything.system.controller;

import com.everything.common.result.Result;
import com.everything.common.security.LoginUser;
import com.everything.common.security.SecurityUtils;
import com.everything.system.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

/**
 * 权限控制器
 */
@RestController
@RequestMapping("/system/permission")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    /**
     * 获取当前用户的按钮权限列表
     */
    @GetMapping("/buttons")
    public Result<Set<String>> getButtonPermissions() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return Result.success(Set.of());
        }
        Set<String> permissions = permissionService.getUserButtonPermissions(
                loginUser.getUserId(),
                loginUser.getRoleIds()
        );
        return Result.success(permissions);
    }
}
