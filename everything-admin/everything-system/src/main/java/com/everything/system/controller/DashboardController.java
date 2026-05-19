package com.everything.system.controller;

import com.everything.common.result.Result;
import com.everything.system.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 首页/仪表盘控制器
 */
@Tag(name = "首页仪表盘")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 获取首页统计数据
     */
    @Operation(summary = "获取首页统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = dashboardService.getStats();
        return Result.success(stats);
    }

    /**
     * 获取用户增长趋势
     */
    @Operation(summary = "获取用户增长趋势")
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getTrend(@RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> trend = dashboardService.getUserTrend(days);
        return Result.success(trend);
    }

    /**
     * 获取部门统计分布
     */
    @Operation(summary = "获取部门统计分布")
    @GetMapping("/dept-stats")
    public Result<List<Map<String, Object>>> getDeptStats() {
        List<Map<String, Object>> deptStats = dashboardService.getDeptStats();
        return Result.success(deptStats);
    }

    /**
     * 获取最近活动日志
     */
    @Operation(summary = "获取最近活动日志")
    @GetMapping("/recent-activities")
    public Result<List<Map<String, Object>>> getRecentActivities(
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit) {
        List<Map<String, Object>> activities = dashboardService.getRecentActivities(limit);
        return Result.success(activities);
    }
}
