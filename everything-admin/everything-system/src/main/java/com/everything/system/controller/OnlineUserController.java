package com.everything.system.controller;

import com.everything.common.result.Result;
import com.everything.common.security.LoginUser;
import com.everything.system.service.OnlineUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 在线用户控制器
 */
@Tag(name = "在线用户")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/online")
public class OnlineUserController {

    private final OnlineUserService onlineUserService;

    /**
     * 获取在线用户列表
     */
    @Operation(summary = "获取在线用户列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:online:list')")
    public Result<List<LoginUser>> list(@RequestParam(required = false) String username) {
        List<LoginUser> users;
        if (username != null && !username.isBlank()) {
            users = onlineUserService.searchByUsername(username);
        } else {
            users = onlineUserService.getOnlineUsers();
        }
        return Result.success(users);
    }

    /**
     * 获取在线用户数量
     */
    @Operation(summary = "获取在线用户数量")
    @GetMapping("/count")
    @PreAuthorize("hasAuthority('system:online:list')")
    public Result<Integer> count() {
        return Result.success(onlineUserService.getOnlineCount());
    }

    /**
     * 强制用户下线
     */
    @Operation(summary = "强制用户下线")
    @DeleteMapping("/{token}")
    @PreAuthorize("hasAuthority('system:online:forceLogout')")
    public Result<Void> forceLogout(@PathVariable String token) {
        onlineUserService.forceLogout(token);
        Result<Void> result = Result.success();
        result.setMessage("强制下线成功");
        return result;
    }
}
