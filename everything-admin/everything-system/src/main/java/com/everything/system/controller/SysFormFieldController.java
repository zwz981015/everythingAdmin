package com.everything.system.controller;

import com.everything.common.result.Result;
import com.everything.system.entity.SysFormField;
import com.everything.system.service.SysFormFieldService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 自定义表单字段控制器
 */
@Tag(name = "自定义表单字段")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/form/field")
public class SysFormFieldController {

    private final SysFormFieldService sysFormFieldService;

    /**
     * 根据表单ID查询字段列表
     */
    @Operation(summary = "根据表单ID查询字段列表")
    @GetMapping("/list/{formId}")
    @PreAuthorize("hasAuthority('system:form:field:list')")
    public Result<List<SysFormField>> listByFormId(@PathVariable Long formId) {
        return Result.success(sysFormFieldService.listByFormId(formId));
    }

    /**
     * 创建字段
     */
    @Operation(summary = "创建字段")
    @PostMapping
    @PreAuthorize("hasAuthority('system:form:field:add')")
    public Result<Void> create(@RequestBody SysFormField formField) {
        sysFormFieldService.save(formField);
        return Result.success();
    }

    /**
     * 批量创建字段
     */
    @Operation(summary = "批量创建字段")
    @PostMapping("/batch")
    @PreAuthorize("hasAuthority('system:form:field:add')")
    public Result<Void> createBatch(@RequestBody List<SysFormField> formFields) {
        if (formFields == null || formFields.isEmpty()) {
            return Result.error("字段列表不能为空");
        }
        for (SysFormField field : formFields) {
            if (field.getFieldName() == null || field.getFieldName().isBlank()) {
                return Result.error("字段名称不能为空");
            }
            if (field.getFieldLabel() == null || field.getFieldLabel().isBlank()) {
                return Result.error("字段标签不能为空");
            }
        }
        sysFormFieldService.saveBatch(formFields);
        return Result.success();
    }

    /**
     * 更新字段
     */
    @Operation(summary = "更新字段")
    @PutMapping
    @PreAuthorize("hasAuthority('system:form:field:edit')")
    public Result<Void> update(@RequestBody SysFormField formField) {
        sysFormFieldService.updateById(formField);
        return Result.success();
    }

    /**
     * 删除字段
     */
    @Operation(summary = "删除字段")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:form:field:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        sysFormFieldService.removeById(id);
        return Result.success();
    }

    /**
     * 统计指定表单已提交的数据条数
     */
    @Operation(summary = "统计数据条数")
    @GetMapping("/count/{formId}")
    @PreAuthorize("hasAuthority('system:form:field:list')")
    public Result<Long> countDataByFormId(@PathVariable Long formId) {
        return Result.success(sysFormFieldService.countDataByFormId(formId));
    }
}
