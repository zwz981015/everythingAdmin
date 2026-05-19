package com.everything.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.everything.common.result.Result;
import com.everything.system.entity.LogLogin;
import com.everything.system.service.LogLoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 登录日志控制器
 */
@Tag(name = "登录日志")
@RestController
@RequestMapping("/system/log-login")
@RequiredArgsConstructor
public class LogLoginController {

    private final LogLoginService logLoginService;

    /**
     * 分页查询登录日志
     */
    @Operation(summary = "分页查询登录日志")
    @GetMapping("/page")
    public Result<IPage<LogLogin>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String status
    ) {
        IPage<LogLogin> page = logLoginService.page(pageNum, pageSize, username, status);
        return Result.success(page);
    }
}
