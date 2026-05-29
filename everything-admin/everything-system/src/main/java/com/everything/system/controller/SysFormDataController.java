package com.everything.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.common.result.Result;
import com.everything.common.security.SecurityUtils;
import com.everything.system.entity.SysFormData;
import com.everything.system.service.SysFormDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 自定义表单数据控制器
 */
@Tag(name = "自定义表单数据")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/form/data")
public class SysFormDataController {

    private final SysFormDataService sysFormDataService;

    /**
     * 分页查询表单数据列表
     */
    @Operation(summary = "分页查询表单数据列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:form:data:list')")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysFormData>> page(
            @RequestParam(required = false) Map<String, Object> query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(sysFormDataService.pageList(query, pageNum, pageSize));
    }

    /**
     * 获取表单数据详情
     */
    @Operation(summary = "获取表单数据详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:form:data:query')")
    public Result<SysFormData> getById(@PathVariable Long id) {
        return Result.success(sysFormDataService.getById(id));
    }

    /**
     * 提交表单数据
     */
    @Operation(summary = "提交表单数据")
    @PostMapping
    @PreAuthorize("hasAuthority('system:form:data:add')")
    public Result<Void> create(@RequestBody SysFormData formData) {
        sysFormDataService.validateDataJson(formData.getFormId(), formData.getDataJson());
        formData.setSubmitterId(SecurityUtils.getUserId());
        formData.setSubmitTime(LocalDateTime.now());
        sysFormDataService.save(formData);
        return Result.success();
    }

    /**
     * 更新表单数据
     */
    @Operation(summary = "更新表单数据")
    @PutMapping
    @PreAuthorize("hasAuthority('system:form:data:edit')")
    public Result<Void> update(@RequestBody SysFormData formData) {
        sysFormDataService.updateById(formData);
        return Result.success();
    }

    /**
     * 删除表单数据
     */
    @Operation(summary = "删除表单数据")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:form:data:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        sysFormDataService.removeById(id);
        return Result.success();
    }

    /**
     * 批量删除表单数据
     */
    @Operation(summary = "批量删除表单数据")
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('system:form:data:delete')")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        sysFormDataService.batchDelete(ids);
        Result<Void> result = Result.success();
        result.setMessage("批量删除成功");
        return result;
    }

    /**
     * 公开提交表单数据（无需认证）
     */
    @Operation(summary = "公开提交表单数据")
    @PostMapping("/public")
    public Result<Void> publicSubmit(@RequestBody SysFormData formData) {
        sysFormDataService.validateDataJson(formData.getFormId(), formData.getDataJson());
        formData.setSubmitterId(null);
        formData.setSubmitTime(LocalDateTime.now());
        sysFormDataService.save(formData);
        return Result.success();
    }

    /**
     * 导出表单数据为 Excel
     */
    @Operation(summary = "导出表单数据为 Excel")
    @GetMapping("/export")
    @PreAuthorize("hasAuthority('system:form:data:list')")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) Long formId) {
        byte[] bytes = sysFormDataService.exportToExcel(formId);
        String filename = URLEncoder.encode("表单数据_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(bytes);
    }
}
