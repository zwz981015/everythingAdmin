package com.everything.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.everything.common.result.Result;
import com.everything.system.entity.LogOperation;
import com.everything.system.service.LogOperationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器
 */
@Tag(name = "操作日志")
@RestController
@RequestMapping("/system/log-operation")
@RequiredArgsConstructor
public class LogOperationController {

    private final LogOperationService logOperationService;

    /**
     * 分页查询操作日志
     */
    @Operation(summary = "分页查询操作日志")
    @GetMapping("/page")
    public Result<IPage<LogOperation>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) Integer status
    ) {
        IPage<LogOperation> page = logOperationService.page(pageNum, pageSize, username, operation, status);
        return Result.success(page);
    }
}
