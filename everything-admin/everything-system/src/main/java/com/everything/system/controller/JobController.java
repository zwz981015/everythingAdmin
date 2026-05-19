package com.everything.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.result.Result;
import com.everything.system.aspect.OperLog;
import com.everything.system.entity.Job;
import com.everything.system.entity.JobLog;
import com.everything.system.service.JobLogService;
import com.everything.system.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 定时任务控制器
 */
@Tag(name = "定时任务")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/job")
public class JobController {

    private final JobService jobService;
    private final JobLogService jobLogService;

    /**
     * 分页查询任务列表
     */
    @Operation(summary = "分页查询任务列表")
    @GetMapping("/page")
    public Result<Page<Job>> page(
            @RequestParam Map<String, Object> query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<Job> page = jobService.pageList(query, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据ID查询任务
     */
    @Operation(summary = "根据ID查询任务")
    @GetMapping("/{jobId}")
    public Result<Job> getById(@PathVariable Long jobId) {
        Job job = jobService.getById(jobId);
        return Result.success(job);
    }

    /**
     * 新增任务
     */
    @Operation(summary = "新增定时任务")
    @OperLog("新增定时任务")
    @PostMapping
    public Result<Void> add(@RequestBody Job job) {
        jobService.insertJob(job);
        return Result.success();
    }

    /**
     * 修改任务
     */
    @Operation(summary = "修改定时任务")
    @OperLog("修改定时任务")
    @PutMapping
    public Result<Void> edit(@RequestBody Job job) {
        jobService.updateJob(job);
        return Result.success();
    }

    /**
     * 删除任务
     */
    @Operation(summary = "删除定时任务")
    @OperLog("删除定时任务")
    @DeleteMapping("/{jobIds}")
    public Result<Void> remove(@PathVariable List<Long> jobIds) {
        jobService.deleteJobByIds(jobIds);
        return Result.success();
    }

    /**
     * 暂停任务
     */
    @Operation(summary = "暂停定时任务")
    @OperLog("暂停定时任务")
    @PutMapping("/pause/{jobId}")
    public Result<Void> pause(@PathVariable Long jobId) {
        jobService.pauseJob(jobId);
        return Result.success();
    }

    /**
     * 恢复任务
     */
    @Operation(summary = "恢复定时任务")
    @OperLog("恢复定时任务")
    @PutMapping("/resume/{jobId}")
    public Result<Void> resume(@PathVariable Long jobId) {
        jobService.resumeJob(jobId);
        return Result.success();
    }

    /**
     * 立即执行一次
     */
    @Operation(summary = "立即执行定时任务")
    @OperLog("执行定时任务")
    @PutMapping("/run/{jobId}")
    public Result<Void> run(@PathVariable Long jobId) {
        jobService.runOnce(jobId);
        return Result.success();
    }

    // ==================== 任务日志 ====================

    /**
     * 分页查询任务日志
     */
    @Operation(summary = "分页查询任务日志")
    @GetMapping("/log/page")
    public Result<Page<JobLog>> logPage(
            @RequestParam Map<String, Object> query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<JobLog> page = jobLogService.pageList(query, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 查询日志详情
     */
    @Operation(summary = "查询任务日志详情")
    @GetMapping("/log/{jobLogId}")
    public Result<JobLog> getLogById(@PathVariable Long jobLogId) {
        JobLog jobLog = jobLogService.getById(jobLogId);
        return Result.success(jobLog);
    }

    /**
     * 删除任务日志
     */
    @Operation(summary = "删除任务日志")
    @OperLog("删除任务日志")
    @DeleteMapping("/log/{jobLogIds}")
    public Result<Void> removeLog(@PathVariable List<Long> jobLogIds) {
        jobLogService.deleteJobLogByIds(jobLogIds);
        return Result.success();
    }

    /**
     * 清空任务日志
     */
    @Operation(summary = "清空任务日志")
    @OperLog("清空任务日志")
    @DeleteMapping("/log/clean")
    public Result<Void> cleanLog() {
        jobLogService.cleanJobLog();
        return Result.success();
    }
}
