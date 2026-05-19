package com.everything.system.controller;

import com.everything.common.result.Result;
import com.everything.system.service.CaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 验证码控制器
 */
@Tag(name = "验证码管理")
@RestController
@RequestMapping("/system/captcha")
@RequiredArgsConstructor
public class CaptchaController {

    private final CaptchaService captchaService;

    /**
     * 获取验证码
     */
    @Operation(summary = "获取验证码")
    @GetMapping("/generate")
    public Result<Map<String, String>> generate() {
        Map<String, String> captcha = captchaService.generateCaptcha();
        if (captcha == null) {
            // 验证码已禁用
            return Result.success();
        }
        return Result.success(captcha);
    }
}
