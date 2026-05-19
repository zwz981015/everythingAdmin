package com.everything.system.controller;

import com.everything.common.result.Result;
import com.everything.system.service.CacheService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 缓存管理控制器
 */
@Tag(name = "缓存管理")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/cache")
public class CacheController {

    private final CacheService cacheService;

    /**
     * 获取Redis缓存信息
     */
    @Operation(summary = "获取缓存信息")
    @GetMapping("/info")
    @PreAuthorize("hasAuthority('system:cache:list')")
    public Result<Map<String, Object>> getCacheInfo() {
        Map<String, Object> info = cacheService.getCacheInfo();
        return Result.success(info);
    }

    /**
     * 获取缓存键列表
     */
    @Operation(summary = "获取缓存键列表")
    @GetMapping("/keys")
    @PreAuthorize("hasAuthority('system:cache:list')")
    public Result<List<String>> getCacheKeys(@RequestParam(required = false, defaultValue = "*") String pattern) {
        List<String> keys = cacheService.getCacheKeys(pattern);
        return Result.success(keys);
    }

    /**
     * 获取缓存值
     */
    @Operation(summary = "获取缓存值")
    @GetMapping("/value/{key}")
    @PreAuthorize("hasAuthority('system:cache:list')")
    public Result<Object> getCacheValue(@PathVariable String key) {
        Object value = cacheService.getCacheValue(key);
        return Result.success(value);
    }

    /**
     * 删除缓存键
     */
    @Operation(summary = "删除缓存键")
    @DeleteMapping("/{key}")
    @PreAuthorize("hasAuthority('system:cache:list')")
    public Result<Void> deleteCacheKey(@PathVariable String key) {
        cacheService.deleteCacheKey(key);
        return Result.success();
    }

    /**
     * 清空匹配模式的缓存
     */
    @Operation(summary = "清空缓存")
    @DeleteMapping("/clear")
    @PreAuthorize("hasAuthority('system:cache:list')")
    public Result<Void> clearCache(@RequestParam(required = false, defaultValue = "*") String pattern) {
        cacheService.clearCache(pattern);
        return Result.success();
    }
}
