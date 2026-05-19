package com.everything.system.controller;

import com.everything.common.result.ExcelResultVO;
import com.everything.common.result.Result;
import com.everything.system.entity.SysConfig;
import com.everything.system.model.excel.SysConfigExcelModel;
import com.everything.system.service.SysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 系统配置控制器
 */
@Tag(name = "系统配置")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/config")
public class SysConfigController {

    private final SysConfigService sysConfigService;

    /**
     * 获取配置列表
     */
    @Operation(summary = "获取配置列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:config:list')")
    public Result<List<SysConfig>> list(@RequestParam(required = false) String name,
                                        @RequestParam(required = false) String configKey,
                                        @RequestParam(required = false) String type) {
        List<SysConfig> configs = sysConfigService.list();
        return Result.success(configs);
    }

    /**
     * 获取配置详情
     */
    @Operation(summary = "获取配置详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:config:query')")
    public Result<SysConfig> getById(@PathVariable Long id) {
        return Result.success(sysConfigService.getById(id));
    }

    /**
     * 根据key获取配置值
     */
    @Operation(summary = "根据key获取配置值")
    @GetMapping("/key/{configKey}")
    @PreAuthorize("hasAuthority('system:config:query')")
    public Result<String> getByKey(@PathVariable String configKey) {
        String value = sysConfigService.getByKey(configKey);
        Result<String> result = new Result<>();
        result.setData(value);
        return result;
    }

    /**
     * 获取所有配置Map
     */
    @Operation(summary = "获取所有配置Map")
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('system:config:query')")
    public Result<Map<String, String>> getAllConfigs() {
        return Result.success(sysConfigService.getAllConfigs());
    }

    /**
     * 创建配置
     */
    @Operation(summary = "创建配置")
    @PostMapping
    @PreAuthorize("hasAuthority('system:config:add')")
    public Result<Void> create(@RequestBody SysConfig config) {
        sysConfigService.save(config);
        return Result.success();
    }

    /**
     * 更新配置
     */
    @Operation(summary = "更新配置")
    @PutMapping
    @PreAuthorize("hasAuthority('system:config:edit')")
    public Result<Void> update(@RequestBody SysConfig config) {
        sysConfigService.updateById(config);
        return Result.success();
    }

    /**
     * 更新配置值
     */
    @Operation(summary = "更新配置值")
    @PutMapping("/value/{configKey}")
    @PreAuthorize("hasAuthority('system:config:edit')")
    public Result<Void> updateValue(@PathVariable String configKey, @RequestBody Map<String, String> body) {
        sysConfigService.updateValue(configKey, body.get("configValue"));
        return Result.success();
    }

    /**
     * 删除配置
     */
    @Operation(summary = "删除配置")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:config:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        sysConfigService.removeById(id);
        return Result.success();
    }

    /**
     * 导出配置列表
     */
    @Operation(summary = "导出配置列表")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportConfigs() throws IOException {
        List<SysConfigExcelModel> configs = sysConfigService.exportConfigs();

        java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
        com.alibaba.excel.EasyExcel.write(outputStream)
                .head(SysConfigExcelModel.class)
                .sheet("系统配置")
                .doWrite(configs);

        String filename = URLEncoder.encode("系统配置_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(outputStream.toByteArray());
    }

    /**
     * 导入配置列表
     */
    @Operation(summary = "导入配置列表")
    @PostMapping("/import")
    public Result<ExcelResultVO> importConfigs(@RequestParam("file") MultipartFile file) throws IOException {
        ExcelResultVO result = sysConfigService.importConfigs(file.getInputStream());
        return Result.success(result);
    }
}
