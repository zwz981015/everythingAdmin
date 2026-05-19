package com.everything.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.everything.common.result.Result;
import com.everything.common.security.SecurityUtils;
import com.everything.system.aspect.OperLog;
import com.everything.system.entity.LogLogin;
import com.everything.system.service.AuthService;
import com.everything.system.service.LogLoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 */
@Tag(name = "认证管理")
@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final LogLoginService logLoginService;

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录", description = "使用用户名密码登录系统")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        String captchaKey = loginRequest.get("captchaKey");
        String captchaCode = loginRequest.get("captchaCode");
        Map<String, Object> result = authService.login(username, password, captchaKey, captchaCode);
        return Result.success("登录成功", result);
    }

    /**
     * 用户登出
     */
    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        Result<Void> result = Result.success();
        result.setMessage("登出成功");
        return result;
    }

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/userinfo")
    public Result<Map<String, Object>> getUserInfo() {
        Map<String, Object> userInfo = authService.getUserInfo();
        return Result.success(userInfo);
    }

    /**
     * 修改密码
     */
    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, String> passwordRequest) {
        String oldPassword = passwordRequest.get("oldPassword");
        String newPassword = passwordRequest.get("newPassword");
        authService.changePassword(oldPassword, newPassword);
        Result<Void> result = Result.success();
        result.setMessage("密码修改成功");
        return result;
    }

    /**
     * 更新个人资料
     */
    @OperLog("更新个人资料")
    @Operation(summary = "更新个人资料")
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, String> profileRequest) {
        String nickname = profileRequest.get("nickname");
        String email = profileRequest.get("email");
        String phone = profileRequest.get("phone");
        String avatar = profileRequest.get("avatar");
        String gender = profileRequest.get("gender");
        authService.updateProfile(nickname, email, phone, avatar, gender);
        Result<Void> result = Result.success();
        result.setMessage("资料更新成功");
        return result;
    }

    /**
     * 获取当前用户登录日志
     */
    @Operation(summary = "获取当前用户登录日志")
    @GetMapping("/login-log")
    public Result<IPage<LogLogin>> getLoginLogs(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = SecurityUtils.getUserId();
        IPage<LogLogin> page = logLoginService.pageByUserId(userId, pageNum, pageSize);
        return Result.success(page);
    }
}
